package com.pantheon.world;

import com.pantheon.god.GodDomain;
import com.pantheon.god.GodType;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class GodRealmManager {
   private static final Map<UUID, BlockPos> SAVED_OVERWORLD_POS = new HashMap<>();

   public static void teleportToGodRealm(ServerPlayer player, GodType god) {
      if (player.level().dimension() == Level.OVERWORLD) {
         SAVED_OVERWORLD_POS.put(player.getUUID(), player.blockPosition());
      }

      if (god.domain == GodDomain.ASGARD || god == GodType.THOR) {
         Bifrost.travel(player, true);
         return;
      }

      switch (god.domain) {
         case UNDERWORLD: {
            ServerLevel nether = player.server.getLevel(Level.NETHER);
            if (nether == null) {
               return;
            }

            BlockPos dest = new BlockPos(0, 75, 0);
            buildSafePlatform(nether, dest, god.domain, false);
            player.teleportTo(nether, (double)dest.getX() + 0.5, (double)dest.getY() + 1.5, (double)dest.getZ() + 0.5, 0.0F, 0.0F);
            nether.playSound(null, dest, SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.8F, 0.8F);
            player.displayClientMessage(
               Component.literal("☠ Bem-vindo ao Submundo de " + god.displayName + "!")
                  .withStyle(new ChatFormatting[]{ChatFormatting.DARK_RED, ChatFormatting.BOLD}),
               false
            );
            break;
         }
         case SKY: {
            ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
            if (overworld == null) {
               return;
            }

            BlockPos dest = new BlockPos(player.getBlockX(), 220, player.getBlockZ());
            buildSafePlatform(overworld, dest, god.domain, true);
            overworld.setDayTime(6000L);
            player.teleportTo(overworld, (double)dest.getX() + 0.5, (double)dest.getY() + 1.5, (double)dest.getZ() + 0.5, 0.0F, 0.0F);
            overworld.playSound(null, dest, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.9F, 1.2F);
            String realmName = "Olimpo";
            player.displayClientMessage(
               Component.literal("⚡ Bem-vindo a " + realmName + ", Reino de " + god.displayName + "!")
                  .withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.BOLD}),
               false
            );
            break;
         }
         case MOON: {
            ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
            if (overworld == null) {
               return;
            }

            BlockPos dest = new BlockPos(player.getBlockX(), 235, player.getBlockZ());
            buildMoonPlatform(overworld, dest);
            overworld.setDayTime(18000L);
            player.teleportTo(overworld, (double)dest.getX() + 0.5, (double)dest.getY() + 1.5, (double)dest.getZ() + 0.5, 0.0F, 0.0F);
            overworld.playSound(null, dest, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2F, 0.8F);
            player.displayClientMessage(
               Component.literal("☾ Bem-vindo à Lua, Reino de " + god.displayName + "!")
                  .withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}),
               false
            );
            break;
         }
         case WINTER:
         case ASGARD:
         case COSMIC: {
            ServerLevel world = player.server.getLevel(Level.OVERWORLD);
            if (world == null) {
               return;
            }
            BlockPos at = new BlockPos(player.getBlockX(), 220, player.getBlockZ());
            buildSafePlatform(world, at, god.domain, true);
            player.teleportTo(world, at.getX() + 0.5, at.getY() + 1.5, at.getZ() + 0.5, 0.0F, 0.0F);
            player.displayClientMessage(Component.literal("✦ Bem-vindo a " + god.domain.displayName + ", " + god.displayName + "!").withStyle(ChatFormatting.GOLD), false);
            break;
         }
         case SUN: {
            ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
            if (overworld == null) {
               return;
            }

            overworld.setDayTime(1000L);
            player.displayClientMessage(
               Component.literal("☀ O Sol brilha no auge para " + god.displayName + "!")
                  .withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}),
               false
            );
            break;
         }
         case OCEAN: {
            ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
            if (overworld == null) {
               return;
            }

            BlockPos dest = new BlockPos(player.getBlockX(), Math.max(overworld.getSeaLevel() - 6, 48), player.getBlockZ());
            buildSafePlatform(overworld, dest, god.domain, false);
            player.teleportTo(overworld, (double)dest.getX() + 0.5, (double)dest.getY() + 1.5, (double)dest.getZ() + 0.5, 0.0F, 0.0F);
            player.displayClientMessage(
               Component.literal("≈ Bem-vindo ao Reino Oceânico de " + god.displayName + "!")
                  .withStyle(new ChatFormatting[]{ChatFormatting.DARK_AQUA, ChatFormatting.BOLD}),
               false
            );
            break;
         }
         case DESERT: {
            ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
            if (overworld == null) {
               return;
            }

            BlockPos dest = player.blockPosition();
            buildSafePlatform(overworld, dest, god.domain, false);
            player.displayClientMessage(
               Component.literal("✦ Santuário do Deserto consagrado para " + god.displayName + "!")
                  .withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}),
               false
            );
         }
      }
   }

   public static void returnToOverworld(ServerPlayer player) {
      if (player.level().dimension() == AsgardRealm.KEY) {
         Bifrost.travel(player, false);
         return;
      }
      ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
      if (overworld != null) {
         BlockPos dest = SAVED_OVERWORLD_POS.getOrDefault(player.getUUID(), overworld.getSharedSpawnPos());
         player.teleportTo(overworld, (double)dest.getX() + 0.5, (double)dest.getY() + 1.5, (double)dest.getZ() + 0.5, 0.0F, 0.0F);
         player.displayClientMessage(Component.literal("✦ Você retornou ao mundo normal!").withStyle(ChatFormatting.GREEN), true);
      }
   }

   private static void buildSafePlatform(ServerLevel world, BlockPos center, GodDomain d, boolean clouds) {
      int R = 11;
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            double dist = Math.sqrt(x * x + z * z);
            if (dist > R + 0.4) {
               continue;
            }
            BlockState floor = dist > R - 1 || Math.abs(dist - 6) < 0.5 ? d.trimBlock.defaultBlockState()
               : x == 0 || z == 0 ? d.detailBlock.defaultBlockState() : d.primaryBlock.defaultBlockState();
            world.setBlock(center.offset(x, 0, z), floor, 3);
            world.setBlock(center.offset(x, -1, z), d.secondaryBlock.defaultBlockState(), 3);
            for (int y = 1; y <= 8; y++) {
               world.setBlock(center.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
            }
         }
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8 + Math.PI / 8;
         BlockPos p = center.offset((int) Math.round(Math.cos(a) * 9), 0, (int) Math.round(Math.sin(a) * 9));
         for (int y = 1; y <= 5; y++) {
            world.setBlock(p.above(y), d.pillarBlock.defaultBlockState(), 3);
         }
         world.setBlock(p.above(6), d.trimBlock.defaultBlockState(), 3);
         world.setBlock(p.above(7), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
      }
   }

   private static void buildMoonPlatform(ServerLevel world, BlockPos center) {
      int R = 8;

      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            double dist = Math.sqrt((double)(x * x + z * z));
            if (!(dist > (double)R + 0.5)) {
               BlockState b = dist > (double)R - 1.2
                  ? Blocks.DEEPSLATE_BRICKS.defaultBlockState()
                  : ((x + z) % 3 == 0 ? Blocks.DIORITE.defaultBlockState() : Blocks.CALCITE.defaultBlockState());
               world.setBlock(center.offset(x, 0, z), b, 3);

               for (int y = 1; y <= 6; y++) {
                  world.setBlock(center.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
               }
            }
         }
      }

      world.setBlock(center.offset(-5, 1, -5), Blocks.QUARTZ_PILLAR.defaultBlockState(), 3);
      world.setBlock(center.offset(-5, 2, -5), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
      world.setBlock(center.offset(5, 1, -5), Blocks.QUARTZ_PILLAR.defaultBlockState(), 3);
      world.setBlock(center.offset(5, 2, -5), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
   }
}
