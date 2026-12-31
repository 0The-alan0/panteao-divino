package com.pantheon.network;

import com.pantheon.world.EternityRealm;
import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.ServantOrder;
import com.pantheon.god.GodPowers;
import com.pantheon.god.GodType;
import com.pantheon.item.ModItems;
import com.pantheon.world.GodRealmManager;
import com.pantheon.world.KingdomManager;
import com.pantheon.world.StructureBuilder;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class PantheonNetwork {
   public static void registerPayloads() {
      PayloadTypeRegistry.playC2S().register(PantheonNetwork.SelectGodPayload.ID, PantheonNetwork.SelectGodPayload.CODEC);
      PayloadTypeRegistry.playC2S().register(PantheonNetwork.CommandActionPayload.ID, PantheonNetwork.CommandActionPayload.CODEC);
      PayloadTypeRegistry.playS2C().register(PantheonNetwork.OpenScreenPayload.ID, PantheonNetwork.OpenScreenPayload.CODEC);
   }

   public static void registerServerReceivers() {
      ServerPlayNetworking.registerGlobalReceiver(
         PantheonNetwork.SelectGodPayload.ID,
         (payload, context) -> {
            ServerPlayer player = context.player();
            context.server()
               .execute(
                  () -> {
                     GodType god = GodType.fromId(payload.godId());
                     if (god != null) {
                        var me = PantheonSavedData.get(context.server()).getOrCreate(player.getUUID());
                        if (!player.isCreative() && player.level().dimension() != EternityRealm.KEY && !(me.hasChosenGod && me.god == GodType.ETERNITY)) {
                           player.displayClientMessage(Component.literal("✦ Só a Eternidade pode mudar o seu deus. Coma um Coração do Vazio para ir até ela.").withStyle(ChatFormatting.RED), false);
                           return;
                        }
                        PantheonSavedData.PlayerData chosen = PantheonSavedData.get(context.server()).getOrCreate(player.getUUID());
                        if (!player.isCreative() && (god == GodType.SAMSARA ? !chosen.samsara : god.isCosmic() && !chosen.cosmosUnlocked())) {
                           return;
                        }

                        if (!player.isCreative() && god.isVanilla() && !beatGame(player)) {
                           return;
                        }

                        KingdomManager.dismissServants(player);
                        Inventory inv = player.getInventory();

                        for (int ix = 0; ix < inv.getContainerSize(); ix++) {
                           if (ModItems.isGodWeapon(inv.getItem(ix))) {
                              inv.setItem(ix, ItemStack.EMPTY);
                           }
                        }

                        ItemStack newWeapon = new ItemStack(ModItems.getWeaponForGod(god));
                        if (!inv.add(newWeapon)) {
                           player.drop(newWeapon, false);
                        }

                        ModItems.equipGodArmor(player, god);
                        chosen.form = 0;
                        PantheonSavedData data = PantheonSavedData.get(context.server());
                        data.setPlayerGod(player.getUUID(), god);
                        GodPowers.applyPassiveBuffs(player, god);
                        if (player.level().dimension() == EternityRealm.KEY) {
                           EternityRealm.leave(player);
                        }
                        if (god == GodType.ODIN || god == GodType.LOKI || god == GodType.THOR) {
                           com.pantheon.world.Bifrost.travel(player, god);
                        }
                        player.displayClientMessage(
                           Component.literal("✦ Você agora é " + god.displayName + " — " + god.title + "!")
                              .withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}),
                           false
                        );
                        player.displayClientMessage(
                           Component.literal("  Seus antigos servos desapareceram. Você recebeu sua Armadura Divina e ")
                              .withStyle(ChatFormatting.YELLOW)
                              .append(newWeapon.getHoverName()),
                           false
                        );
                        player.displayClientMessage(
                           Component.literal("  Aperte [X] para usar seu poder especial! Aperte [H] para ordens, Trono, Castelo, Guerra e Reino!")
                              .withStyle(ChatFormatting.AQUA),
                           false
                        );
                     }
                  }
               );
         }
      );
      ServerPlayNetworking.registerGlobalReceiver(PantheonNetwork.CommandActionPayload.ID, (payload, context) -> {
         ServerPlayer player = context.player();
         context.server().execute(() -> handleCommandAction(player, payload.action()));
      });
   }

   public static boolean mortal(ServerPlayer player) {
      if (PantheonSavedData.get(player.server).getOrCreate(player.getUUID()).hasChosenGod) {
         return false;
      }
      player.displayClientMessage(Component.translatable("msg.pantheon.mortal").withStyle(ChatFormatting.YELLOW), false);
      return true;
   }

   // volta a ser um humano normal
   private static void renounce(ServerPlayer player) {
      PantheonSavedData data = PantheonSavedData.get(player.server);
      PantheonSavedData.PlayerData pd = data.getOrCreate(player.getUUID());
      for (var world : player.server.getAllLevels()) {
         for (var s : KingdomManager.getPlayerServants(world, player.getUUID())) {
            s.discard();
         }
      }
      for (PantheonSavedData.PlayerData d : data.everyone()) {
         if (d.master.equals(player.getUUID().toString())) {
            d.master = "";
            d.servantOf = "";
         }
      }
      Inventory inv = player.getInventory();
      boolean heart = false;
      for (int i = 0; i < inv.getContainerSize(); i++) {
         ItemStack stack = inv.getItem(i);
         if (ModItems.isGodWeapon(stack) || ModItems.isGodArmor(stack)) {
            inv.setItem(i, ItemStack.EMPTY);
         }
         heart |= stack.is(ModItems.HEART);
      }
      if (!heart) {
         inv.add(new ItemStack(ModItems.HEART));
      }
      pd.hasChosenGod = false;
      pd.god = GodType.ANUBIS;
      data.setDirty();
      player.removeAllEffects();
      GodPowers.resize(player, null);
      if (!player.isCreative() && !player.isSpectator()) {
         player.getAbilities().mayfly = false;
         player.getAbilities().flying = false;
         player.onUpdateAbilities();
         player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 300, 0));
      }
      player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
      player.displayClientMessage(Component.translatable("msg.pantheon.renounced").withStyle(ChatFormatting.GRAY), false);
   }

   public static void openGodScreen(ServerPlayer player) {
      PantheonSavedData.PlayerData pd = PantheonSavedData.get(player.server).getOrCreate(player.getUUID());
      ServerPlayNetworking.send(player, new PantheonNetwork.OpenScreenPayload("gods", pd.god.id, pd.kingdomsConquered, levels(player, pd)));
   }

   public static void openCommandScreen(ServerPlayer player) {
      if (mortal(player)) {
         return;
      }
      PantheonSavedData.PlayerData pd = PantheonSavedData.get(player.server).getOrCreate(player.getUUID());
      ServerPlayNetworking.send(player, new PantheonNetwork.OpenScreenPayload("commands", pd.god.id, pd.kingdomsConquered, levels(player, pd) + "|" + vassals(player)));
   }

   public static void openGrimoire(ServerPlayer player) {
      PantheonSavedData.PlayerData pd = PantheonSavedData.get(player.server).getOrCreate(player.getUUID());
      ServerPlayNetworking.send(player, new PantheonNetwork.OpenScreenPayload("grimoire", pd.god.id, pd.kingdomsConquered, levels(player, pd)));
   }

   private static String vassals(ServerPlayer player) {
      StringBuilder out = new StringBuilder();
      for (PantheonSavedData.PlayerData d : PantheonSavedData.get(player.server).everyone()) {
         if (d.master.equals(player.getUUID().toString()) && !d.name.isEmpty()) {
            out.append(d.name).append(':').append(d.captain ? 1 : 0).append(',');
         }
      }
      return out.toString();
   }

   private static void actionWithArgument(ServerPlayer player, String action) {
      PantheonSavedData data = PantheonSavedData.get(player.server);
      PantheonSavedData.PlayerData pd = data.getOrCreate(player.getUUID());
      String arg = action.substring(action.indexOf('_') + 1);
      if (action.startsWith("eye_") || action.startsWith("eyeart_")) {
         if (action.startsWith("eye_")) {
            pd.eye = Integer.parseInt(arg) >= 3 ? 3 : 0;   // lado do olho da Eternidade
         } else if (com.pantheon.god.EyeArt.valid(arg)) {
            pd.eyeArt = arg;
         }
         var head = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
         if (ModItems.isGodArmor(head)) {
            ModItems.paintEyes(head, pd);
         }
      } else if (action.startsWith("dismiss_")) {
         KingdomManager.dismissServants(player, Math.max(1, Math.min(10, Integer.parseInt(arg))));
      } else {
         for (PantheonSavedData.PlayerData d : data.everyone()) {
            if (d.master.equals(player.getUUID().toString()) && d.name.equals(arg)) {
               if (action.startsWith("role_")) {
                  d.captain = !d.captain;
               } else {
                  d.master = "";
                  d.servantOf = "";
               }
            }
         }
         openCommandScreen(player);
      }
      data.setDirty();
   }

   // zerou o jogo = matou o Ender Dragon
   private static boolean beatGame(ServerPlayer player) {
      var adv = player.server.getAdvancements().get(net.minecraft.resources.ResourceLocation.withDefaultNamespace("end/kill_dragon"));
      return adv != null && player.getAdvancements().getOrStartProgress(adv).isDone();
   }

   private static String levels(ServerPlayer player, PantheonSavedData.PlayerData pd) {
      StringBuilder out = new StringBuilder();
      for (GodType g : GodType.values()) {
         out.append(pd.level(g)).append(',');
      }
      out.append(pd.samsara ? 1 : 0);
      out.append(',').append(beatGame(player) ? 1 : 0);
      return out.toString();
   }

   public static void handleCommandAction(ServerPlayer player, String action) {
      PantheonSavedData data = PantheonSavedData.get(player.server);
      PantheonSavedData.PlayerData pd = data.getOrCreate(player.getUUID());
      GodType god = pd.god;
      if (action.matches("(eye|eyeart|dismiss|role|kick)_.+")) {
         actionWithArgument(player, action);
         return;
      }
      if (!action.equals("go_overworld") && !action.equals("dismiss") && mortal(player)) {
         return;
      }
      switch (action) {
         case "renounce":
            renounce(player);
            break;
         case "open_menu":
            openCommandScreen(player);
            break;
         case "cast_power":
            GodPowers.tryCastActivePower(player, god);
            break;
         case "second_power":
            if (god == GodType.ETERNITY) {
               GodPowers.castPlanets(player);
            } else if (god == GodType.GALACTON) {
               GodPowers.devourRay(player);
            } else if (god == GodType.SAMSARA) {
               GodPowers.changeForm(player);
            }
            break;
         case "change_god":
            if (god == GodType.ETERNITY) {
               openGodScreen(player);
            }
            break;
         case "summon_captain":
            KingdomManager.summonCaptain(player, god);
            break;
         case "summon_3":
            KingdomManager.summonServants(player, god, 3);
            break;
         case "build_throne":
            StructureBuilder.startThroneBuild(player, god);
            break;
         case "build_castle":
            StructureBuilder.startCastleBuild(player, god);
            break;
         case "attack_kingdom":
            KingdomManager.launchKingdomAttack(player, god);
            break;
         case "tp_battle":
            KingdomManager.teleportToEnemyKingdom(player);
            break;
         case "go_realm":
            GodRealmManager.teleportToGodRealm(player, god);
            break;
         case "go_overworld":
            GodRealmManager.returnToOverworld(player);
            break;
         case "order_follow":
            KingdomManager.setAllServantsOrder(player, ServantOrder.FOLLOW, null);
            break;
         case "order_guard":
            KingdomManager.setAllServantsOrder(player, ServantOrder.GUARD, player.blockPosition());
            break;
         case "order_gather":
            KingdomManager.setAllServantsOrder(player, ServantOrder.GATHER, player.blockPosition());
            break;
         case "dismiss":
            KingdomManager.dismissServants(player);
      }
   }

   public static record CommandActionPayload(String action) implements CustomPacketPayload {
      public static final Type<PantheonNetwork.CommandActionPayload> ID = new Type(ResourceLocation.fromNamespaceAndPath("pantheon", "command_action"));
      public static final StreamCodec<RegistryFriendlyByteBuf, PantheonNetwork.CommandActionPayload> CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8, PantheonNetwork.CommandActionPayload::action, PantheonNetwork.CommandActionPayload::new
      );

      public Type<? extends CustomPacketPayload> type() {
         return ID;
      }
   }

   public static record OpenScreenPayload(String screenName, String currentGodId, int conquered, String levels) implements CustomPacketPayload {
      public static final Type<PantheonNetwork.OpenScreenPayload> ID = new Type(ResourceLocation.fromNamespaceAndPath("pantheon", "open_screen"));
      public static final StreamCodec<RegistryFriendlyByteBuf, PantheonNetwork.OpenScreenPayload> CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8,
         PantheonNetwork.OpenScreenPayload::screenName,
         ByteBufCodecs.STRING_UTF8,
         PantheonNetwork.OpenScreenPayload::currentGodId,
         ByteBufCodecs.INT,
         PantheonNetwork.OpenScreenPayload::conquered,
         ByteBufCodecs.STRING_UTF8,
         PantheonNetwork.OpenScreenPayload::levels,
         PantheonNetwork.OpenScreenPayload::new
      );

      public Type<? extends CustomPacketPayload> type() {
         return ID;
      }
   }

   public static record SelectGodPayload(String godId) implements CustomPacketPayload {
      public static final Type<PantheonNetwork.SelectGodPayload> ID = new Type(ResourceLocation.fromNamespaceAndPath("pantheon", "select_god"));
      public static final StreamCodec<RegistryFriendlyByteBuf, PantheonNetwork.SelectGodPayload> CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8, PantheonNetwork.SelectGodPayload::godId, PantheonNetwork.SelectGodPayload::new
      );

      public Type<? extends CustomPacketPayload> type() {
         return ID;
      }
   }
}
