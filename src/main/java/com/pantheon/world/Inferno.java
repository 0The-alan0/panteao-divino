package com.pantheon.world;

import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.ModEntities;
import com.pantheon.entity.SamsaraBossEntity;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

// Santuario de fogo no Nether: sala do puzzle, portao, arena e trono das almas.
// Coordenadas relativas ao centro do piso; entra-se pelo lado -z.
public final class Inferno {
   // as quatro chamas: broto, sol, noite e luz
   private static final Block[] CYCLE = {Blocks.VERDANT_FROGLIGHT, Blocks.SHROOMLIGHT, Blocks.CRYING_OBSIDIAN, Blocks.PEARLESCENT_FROGLIGHT};
   private static final int[][] ALTARS = {{-7, -29}, {-7, -22}, {7, -29}, {7, -22}};
   private static final int[][] ORDERS = {{0, 1, 2, 3}, {2, 0, 3, 1}, {1, 3, 0, 2}, {3, 2, 1, 0}, {2, 3, 1, 0}, {1, 0, 3, 2}};
   private static final Set<UUID> TOLD = new HashSet<>();
   private static int progress = 0;
   private static long bossWait = 0;

   public static void register() {
      UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
         if (level.isClientSide || hand != InteractionHand.MAIN_HAND || level.dimension() != Level.NETHER || !(player instanceof ServerPlayer p)) {
            return InteractionResult.PASS;
         }
         PantheonSavedData data = PantheonSavedData.get(p.server);
         if (data.inferno == null || data.gateOpen) {
            return InteractionResult.PASS;
         }
         for (int i = 0; i < 4; i++) {
            BlockPos base = data.inferno.offset(ALTARS[i][0], 1, ALTARS[i][1]);
            if (hit.getBlockPos().equals(base) || hit.getBlockPos().equals(base.above())) {
               touch(p, data, i);
               return InteractionResult.SUCCESS;
            }
         }
         return InteractionResult.PASS;
      });
   }

   private static void touch(ServerPlayer p, PantheonSavedData data, int altar) {
      ServerLevel w = p.serverLevel();
      BlockPos at = data.inferno.offset(ALTARS[altar][0], 3, ALTARS[altar][1]);
      if (ORDERS[data.altarOrder][progress] == altar) {
         progress++;
         w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 40, 0.3, 0.6, 0.3, 0.03);
         w.playSound(null, at, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 2.0F, 0.6F + progress * 0.25F);
         p.displayClientMessage(Component.translatable("msg.pantheon.altar_ok", progress).withStyle(ChatFormatting.GOLD), true);
      } else {
         progress = 0;
         p.igniteForSeconds(2.0F);
         w.playSound(null, at, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 1.0F, 0.6F);
         p.displayClientMessage(Component.translatable("msg.pantheon.altar_wrong").withStyle(ChatFormatting.RED), false);
      }
      if (progress >= 4) {
         progress = 0;
         openGate(w, data);
         p.displayClientMessage(Component.translatable("msg.pantheon.gate").withStyle(ChatFormatting.LIGHT_PURPLE), false);
      }
   }

   public static void openGate(ServerLevel w, PantheonSavedData data) {
      data.gateOpen = true;
      data.setDirty();
      for (int x = -2; x <= 2; x++) {
         for (int y = 1; y <= 6; y++) {
            set(w, data.inferno.offset(x, y, -18), Blocks.AIR);
         }
      }
      w.playSound(null, data.inferno.offset(0, 3, -18), SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.8F, 0.6F);
   }

   public static void tick(MinecraftServer server) {
      if (server.getTickCount() % 10 != 0) {
         return;
      }
      ServerLevel w = server.getLevel(Level.NETHER);
      if (w == null) {
         return;
      }
      PantheonSavedData data = PantheonSavedData.get(server);
      for (ServerPlayer p : w.players()) {
         if (data.inferno == null) {
            build(w, data, new BlockPos(p.getBlockX() + 72, 60, p.getBlockZ()));
         }
         if (TOLD.add(p.getUUID()) && !data.getOrCreate(p.getUUID()).samsara) {
            p.displayClientMessage(Component.translatable("msg.pantheon.inferno",
               data.inferno.getX(), data.inferno.getY() + 1, data.inferno.getZ() - 32).withStyle(ChatFormatting.GOLD), false);
         }
      }
      TOLD.removeIf(id -> w.players().stream().noneMatch(p -> p.getUUID().equals(id)));
      BlockPos c = data.inferno;
      if (c == null || !w.isLoaded(c)) {
         return;
      }
      // almas girando em volta do trono
      for (int i = 0; i < 8; i++) {
         double a = server.getTickCount() * 0.05 + i * Math.PI / 4;
         w.sendParticles(ParticleTypes.SOUL, c.getX() + 0.5 + Math.cos(a) * 5, c.getY() + 3 + (i % 4), c.getZ() + 12.5 + Math.sin(a) * 2.5, 1, 0.1, 0.2, 0.1, 0.01);
      }
      AABB arena = new AABB(c).inflate(16, 18, 16);
      boolean someone = w.players().stream().anyMatch(p -> !p.isSpectator() && p.getZ() > c.getZ() - 16 && arena.contains(p.position()));
      boolean alive = !w.getEntitiesOfClass(SamsaraBossEntity.class, arena.inflate(40)).isEmpty();
      if (alive) {
         bossWait = w.getGameTime() + 1200;
      } else if (someone && data.gateOpen && w.getGameTime() >= bossWait) {
         summonBoss(w, c);
      }
   }

   public static void summonBoss(ServerLevel w, BlockPos c) {
      SamsaraBossEntity boss = ModEntities.BOSS.create(w);
      if (boss != null) {
         boss.moveTo(c.getX() + 0.5, c.getY() + 3, c.getZ() + 6.5, 180.0F, 0.0F);
         boss.setHome(c);
         w.addFreshEntity(boss);
         w.playSound(null, c, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5F, 0.6F);
         w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, boss.getX(), boss.getY() + 3, boss.getZ(), 300, 2, 3, 2, 0.08);
      }
   }

   private static void set(ServerLevel w, BlockPos p, Block b) {
      w.setBlock(p, b.defaultBlockState(), 2);
   }

   private static void box(ServerLevel w, BlockPos c, int x0, int y0, int z0, int x1, int y1, int z1, Block b) {
      for (int x = x0; x <= x1; x++) {
         for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
               set(w, c.offset(x, y, z), b);
            }
         }
      }
   }

   public static void build(ServerLevel w, PantheonSavedData data, BlockPos c) {
      data.inferno = c;
      data.altarOrder = w.random.nextInt(ORDERS.length);
      data.gateOpen = false;
      data.setDirty();
      // casca e interior
      box(w, c, -17, -2, -35, 17, 18, 17, Blocks.POLISHED_BLACKSTONE_BRICKS);
      box(w, c, -16, 1, -34, 16, 16, 16, Blocks.AIR);
      box(w, c, -16, 0, -34, 16, 0, 16, Blocks.BLACKSTONE);
      for (int x = -16; x <= 16; x++) {
         for (int z = -34; z <= 16; z++) {
            if ((Math.abs(x) % 6 == 3 && Math.abs(z) % 6 == 3) || (x == 0 && z % 2 == 0)) {
               set(w, c.offset(x, 0, z), Blocks.MAGMA_BLOCK);
            }
         }
      }
      // fogo eterno nas paredes
      for (int z = -33; z <= 15; z += 3) {
         for (int x : new int[]{-16, 16}) {
            box(w, c, x, 1, z, x, 2, z, Blocks.NETHER_BRICKS);
            set(w, c.offset(x, 3, z), Blocks.NETHERRACK);
            set(w, c.offset(x, 4, z), Blocks.FIRE);
            set(w, c.offset(x, 9, z), Blocks.SHROOMLIGHT);
            set(w, c.offset(x, 14, z), Blocks.SHROOMLIGHT);
         }
      }
      for (int x = -12; x <= 12; x += 6) {
         for (int z = -30; z <= 12; z += 7) {
            set(w, c.offset(x, 17, z), Blocks.SHROOMLIGHT);
            set(w, c.offset(x, 16, z), Blocks.AIR);
         }
      }
      // entrada
      box(w, c, -2, 1, -35, 2, 5, -35, Blocks.AIR);
      box(w, c, -4, 0, -42, 4, 0, -36, Blocks.POLISHED_BLACKSTONE_BRICKS);
      box(w, c, -4, 1, -42, 4, 8, -36, Blocks.AIR);
      for (int x : new int[]{-4, 4}) {
         set(w, c.offset(x, 0, -37), Blocks.NETHERRACK);
         set(w, c.offset(x, 1, -37), Blocks.FIRE);
      }
      // parede do portao (dura de quebrar) com o mural da ordem
      box(w, c, -16, 1, -18, 16, 16, -18, Blocks.REINFORCED_DEEPSLATE);
      box(w, c, -2, 1, -18, 2, 6, -18, Blocks.CRYING_OBSIDIAN);
      for (int i = 0; i < 4; i++) {
         int x = -6 + i * 4;
         box(w, c, x - 1, 8, -18, x + 1, 10, -18, CYCLE[ORDERS[data.altarOrder][i]]);
      }
      // altares
      for (int i = 0; i < 4; i++) {
         BlockPos a = c.offset(ALTARS[i][0], 1, ALTARS[i][1]);
         set(w, a, CYCLE[i]);
         set(w, a.above(), Blocks.SOUL_LANTERN);
      }
      // trono das almas
      box(w, c, -7, 1, 10, 7, 1, 16, Blocks.POLISHED_BLACKSTONE);
      box(w, c, -5, 2, 12, 5, 2, 16, Blocks.POLISHED_BLACKSTONE);
      box(w, c, -3, 3, 13, 3, 3, 16, Blocks.GILDED_BLACKSTONE);
      box(w, c, -3, 4, 15, 3, 11, 16, Blocks.CRYING_OBSIDIAN);
      box(w, c, -1, 5, 14, 1, 9, 14, Blocks.SOUL_SOIL);
      for (int x : new int[]{-4, 4}) {
         box(w, c, x, 3, 13, x, 6, 16, Blocks.GILDED_BLACKSTONE);
         set(w, c.offset(x, 7, 13), Blocks.SOUL_LANTERN);
      }
      for (int x = -3; x <= 3; x += 2) {
         box(w, c, x, 12, 15, x, 12 + (3 - Math.abs(x)), 16, Blocks.BONE_BLOCK);
         set(w, c.offset(x, 4, 13), Blocks.SOUL_SOIL);
         set(w, c.offset(x, 5, 13), Blocks.SOUL_FIRE);
      }
   }
}
