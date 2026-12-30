package com.pantheon;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.pantheon.block.ModBlocks;
import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.ModEntities;
import com.pantheon.entity.ServantOrder;
import com.pantheon.god.GodPowers;
import com.pantheon.god.GodType;
import com.pantheon.item.ModItems;
import com.pantheon.network.PantheonNetwork;
import com.pantheon.world.GodRealmManager;
import com.pantheon.world.KingdomManager;
import com.pantheon.world.StructureBuilder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PantheonMod implements ModInitializer {
   public static final String MOD_ID = "pantheon";
   public static final Logger LOGGER = LoggerFactory.getLogger("pantheon");
   private int buffTickCounter = 0;

   public void onInitialize() {
      ModBlocks.init();
      ModItems.init();
      ModEntities.init();
      PantheonNetwork.registerPayloads();
      PantheonNetwork.registerServerReceivers();
      ServerPlayConnectionEvents.JOIN
         .register(
            (Join)(handler, sender, server) -> {
               ServerPlayer player = handler.player;
               PantheonSavedData data = PantheonSavedData.get(server);
               PantheonSavedData.PlayerData pd = data.getOrCreate(player.getUUID());
               if (!pd.starterKitGiven) {
                  pd.starterKitGiven = true;
                  data.setDirty();
                  player.getInventory().add(new ItemStack(ModItems.HEART));
                  player.getInventory().add(new ItemStack(ModItems.PANTHEON_TOME));
                  player.displayClientMessage(
                     Component.literal("✦ Bem-vindo ao Panteão Divino!").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}), false
                  );
                  player.displayClientMessage(
                     Component.literal("  Abra o Grimório do Panteão para aprender tudo sobre o mod.").withStyle(ChatFormatting.YELLOW), false
                  );
                  player.displayClientMessage(
                     Component.literal("  Aperte X para poderes e H para comandar servos.")
                        .withStyle(ChatFormatting.AQUA),
                     false
                  );
               }
            }
         );
      // tira os quadros que a 1.7.0 pendurou na Lua
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
         String dim = world.dimension().location().getPath();
         if (entity instanceof net.minecraft.world.entity.decoration.Painting p && (dim.equals("world_khonshu") || dim.equals("world_artemis"))
               && p.getVariant().unwrapKey().map(k -> k.location().getNamespace().equals("pantheon")).orElse(false)) {
            world.getServer().tell(new net.minecraft.server.TickTask(world.getServer().getTickCount() + 1, p::discard));
         }
      });
      com.pantheon.world.Inferno.register();
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> {
         com.pantheon.world.Inferno.tick(server);
         StructureBuilder.tick(server);
         com.pantheon.god.PowerFx.tick();
         GodPowers.tickPlanets(server);
         com.pantheon.world.Duels.tick(server);
         com.pantheon.world.Bifrost.tick(server);
         if (++this.buffTickCounter >= 80) {
            this.buffTickCounter = 0;
            PantheonSavedData data = PantheonSavedData.get(server);

            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
               PantheonSavedData.PlayerData pd = data.getOrCreate(p.getUUID());
               if (pd.hasChosenGod) {
                  GodPowers.applyPassiveBuffs(p, pd.god);
               }
            }
         }
      });
      net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, killer, victim) -> {
         if (killer instanceof ServerPlayer player) {
            int xp = victim.getMaxHealth() >= 150.0F ? 40
               : victim instanceof com.pantheon.entity.ServantEntity s && s.isEnemy() ? 5
               : victim instanceof net.minecraft.world.entity.monster.Enemy ? 2 : 1;
            com.pantheon.god.Levels.addXp(player, xp);
         }
      });
      // /panteaoevoluir sobe o deus atual ao nivel 20; /panteaoevoluir todos sobe todos.
      net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler, srv) -> com.pantheon.world.Bifrost.cancel(handler.getPlayer()));
      CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
         Commands.literal("panteaoevoluir").requires(src -> src.hasPermission(2))
            .executes(ctx -> {
               ServerPlayer p = ctx.getSource().getPlayerOrException();
               PantheonSavedData data = PantheonSavedData.get(p.server);
               PantheonSavedData.PlayerData pd = data.getOrCreate(p.getUUID());
               pd.levels[pd.god.ordinal()] = 20;
               data.setDirty();
               ctx.getSource().sendSuccess(() -> Component.literal(pd.god.displayName + " agora é nível 20!"), false);
               return 1;
            })
            .then(Commands.literal("todos").executes(ctx -> {
               ServerPlayer p = ctx.getSource().getPlayerOrException();
               PantheonSavedData data = PantheonSavedData.get(p.server);
               java.util.Arrays.fill(data.getOrCreate(p.getUUID()).levels, 20);
               data.setDirty();
               ctx.getSource().sendSuccess(() -> Component.literal("Todos os deuses agora são nível 20!"), false);
               return 1;
            }))));
      // Atalho para testar (so com cheats): /panteaonivel 20 poe todos os deuses nesse nivel.
      CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
         Commands.literal("panteaoasgard").requires(src -> src.hasPermission(2)).executes(ctx -> {
            for (com.pantheon.god.GodType d : com.pantheon.god.GodType.values()) {
               com.pantheon.world.Realms.ensure(ctx.getSource().getServer(), d);
            }
            ctx.getSource().sendSuccess(() -> Component.literal("Reinos prontos"), false);
            return 1;
         })));
      CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
         Commands.literal("panteaonivel").requires(src -> src.hasPermission(2))
            .then(Commands.argument("nivel", IntegerArgumentType.integer(1, 20)).executes(ctx -> {
               ServerPlayer p = ctx.getSource().getPlayerOrException();
               PantheonSavedData data = PantheonSavedData.get(p.server);
               java.util.Arrays.fill(data.getOrCreate(p.getUUID()).levels, IntegerArgumentType.getInteger(ctx, "nivel"));
               data.setDirty();
               return 1;
            }))));
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registryAccess, environment) -> dispatcher.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                                      "panteao"
                                                   )
                                                   .executes(ctx -> {
                                                      ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
                                                      PantheonNetwork.openGodScreen(p);
                                                      return 1;
                                                   }))
                                                .then(Commands.literal("menu").executes(ctx -> {
                                                   PantheonNetwork.openCommandScreen(((CommandSourceStack)ctx.getSource()).getPlayerOrException());
                                                   return 1;
                                                })))
                                             .then(((LiteralArgumentBuilder)Commands.literal("servos").executes(ctx -> {
                                                ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
                                                if (PantheonNetwork.mortal(p)) return 0;
                                                GodType g = PantheonSavedData.get(p.server).getPlayerGod(p.getUUID());
                                                KingdomManager.summonServants(p, g, 3);
                                                return 1;
                                             })).then(Commands.argument("quantidade", IntegerArgumentType.integer(1, 20)).executes(ctx -> {
                                                ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
                                                int count = IntegerArgumentType.getInteger(ctx, "quantidade");
                                                if (PantheonNetwork.mortal(p)) return 0;
                                                GodType g = PantheonSavedData.get(p.server).getPlayerGod(p.getUUID());
                                                KingdomManager.summonServants(p, g, count);
                                                return 1;
                                             }))))
                                          .then(Commands.literal("trono").executes(ctx -> {
                                             ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
                                             if (PantheonNetwork.mortal(p)) return 0;
                                             GodType g = PantheonSavedData.get(p.server).getPlayerGod(p.getUUID());
                                             StructureBuilder.startThroneBuild(p, g);
                                             return 1;
                                          })))
                                       .then(Commands.literal("castelo").executes(ctx -> {
                                          ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
                                          if (PantheonNetwork.mortal(p)) return 0;
                                          GodType g = PantheonSavedData.get(p.server).getPlayerGod(p.getUUID());
                                          StructureBuilder.startCastleBuild(p, g);
                                          return 1;
                                       })))
                                    .then(Commands.literal("atacar").executes(ctx -> {
                                       ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
                                       if (PantheonNetwork.mortal(p)) return 0;
                                       GodType g = PantheonSavedData.get(p.server).getPlayerGod(p.getUUID());
                                       KingdomManager.launchKingdomAttack(p, g);
                                       return 1;
                                    })))
                                 .then(Commands.literal("tp_batalha").executes(ctx -> {
                                    KingdomManager.teleportToEnemyKingdom(((CommandSourceStack)ctx.getSource()).getPlayerOrException());
                                    return 1;
                                 })))
                              .then(Commands.literal("reino").executes(ctx -> {
                                 ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
                                 if (PantheonNetwork.mortal(p)) return 0;
                                 GodType g = PantheonSavedData.get(p.server).getPlayerGod(p.getUUID());
                                 GodRealmManager.teleportToGodRealm(p, g);
                                 return 1;
                              })))
                           .then(Commands.literal("voltar").executes(ctx -> {
                              GodRealmManager.returnToOverworld(((CommandSourceStack)ctx.getSource()).getPlayerOrException());
                              return 1;
                           })))
                        .then(Commands.literal("ordem").then(Commands.argument("tipo", StringArgumentType.word()).executes(ctx -> {
                           ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
                           if (PantheonNetwork.mortal(p)) return 0;
                           String tipo = StringArgumentType.getString(ctx, "tipo").toLowerCase();
                           switch (tipo) {
                              case "seguir":
                              case "follow":
                                 KingdomManager.setAllServantsOrder(p, ServantOrder.FOLLOW, null);
                                 break;
                              case "proteger":
                              case "guard":
                                 KingdomManager.setAllServantsOrder(p, ServantOrder.GUARD, p.blockPosition());
                                 break;
                              case "trabalhar":
                              case "gather":
                                 KingdomManager.setAllServantsOrder(p, ServantOrder.GATHER, p.blockPosition());
                                 break;
                              default:
                                 p.displayClientMessage(
                                    Component.literal("Ordens válidas: seguir, proteger, trabalhar").withStyle(ChatFormatting.YELLOW), false
                                 );
                           }

                           return 1;
                        }))))
                     .then(
                        Commands.literal("status")
                           .executes(
                              ctx -> {
                                 ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
                                 PantheonSavedData.PlayerData pd = PantheonSavedData.get(p.server).getOrCreate(p.getUUID());
                                 int count = KingdomManager.getPlayerServants(p.serverLevel(), p.getUUID()).size();
                                 p.displayClientMessage(
                                    Component.literal("✦ Deus atual: " + pd.god.displayName + " (" + pd.god.domain.displayName + ")")
                                       .withStyle(ChatFormatting.GOLD),
                                    false
                                 );
                                 p.displayClientMessage(
                                    Component.literal("  Servos ativos: " + count + " | Reinos conquistados: " + pd.kingdomsConquered)
                                       .withStyle(ChatFormatting.AQUA),
                                    false
                                 );
                                 return 1;
                              }
                           )
                     )
               )
         );
      LOGGER.info("Panteão Divino carregado com sucesso!");
   }
}
