package com.pantheon.world;

import com.pantheon.data.PantheonSavedData;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Animacao: faixa colorida desce, leva o jogador, some e deixa a marca no chao.
public final class Bifrost {
   private static final int[] COLORS = {0xFF2030, 0xFF8C00, 0xFFE600, 0x30E050, 0x20C8FF, 0x2850FF, 0xA040FF};
   private static final Map<UUID, Trip> TRIPS = new HashMap<>();
   private static final int GO = 50;

   private static final class Trip {
      final boolean toAsgard;
      int age;
      Vec3 from;
      Vec3 to;
      ServerLevel fromWorld;
      ServerLevel toWorld;

      Trip(boolean toAsgard) {
         this.toAsgard = toAsgard;
      }
   }

   public static void travel(ServerPlayer player, boolean toAsgard) {
      if (TRIPS.containsKey(player.getUUID()) || (toAsgard && player.level().dimension() == AsgardRealm.KEY)) {
         return;
      }
      Trip t = new Trip(toAsgard);
      t.from = player.position();
      t.fromWorld = player.serverLevel();
      TRIPS.put(player.getUUID(), t);
      t.fromWorld.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 2.0F, 1.4F);
   }

   private static DustParticleOptions dust(int rgb, float size) {
      return new DustParticleOptions(new Vector3f((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F), size);
   }

   private static void spawn(ServerLevel w, ParticleOptions p, double x, double y, double z) {
      for (ServerPlayer viewer : w.players()) {
         w.sendParticles(viewer, p, true, x, y, z, 1, 0, 0, 0, 0);
      }
   }

   private static void beam(ServerLevel w, Vec3 at, int age, double bottom) {
      for (int c = 0; c < COLORS.length; c++) {
         DustParticleOptions d = dust(COLORS[c], 2.5F);
         double a = Math.PI * 2 * c / COLORS.length + age * 0.25;
         for (double h = bottom; h < 36; h += 1.2) {
            spawn(w, d, at.x + Math.cos(a) * 1.3, at.y + h, at.z + Math.sin(a) * 1.3);
         }
      }
      for (double h = bottom; h < 36; h += 2.0) {
         spawn(w, ParticleTypes.END_ROD, at.x, at.y + h, at.z);
      }
   }

   private static void mark(ServerLevel w, Vec3 at) {
      DustParticleOptions gold = dust(0xFFC840, 1.3F);
      DustParticleOptions white = dust(0xE8F8FF, 1.0F);
      double y = at.y + 0.1;
      for (int i = 0; i < 64; i++) {
         double a = Math.PI * 2 * i / 64;
         spawn(w, gold, at.x + Math.cos(a) * 3.5, y, at.z + Math.sin(a) * 3.5);
         spawn(w, gold, at.x + Math.cos(a) * 2.6, y, at.z + Math.sin(a) * 2.6);
      }
      // estrela entrelacada no centro
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * 2 * k / 8;
         double b = Math.PI * 2 * (k + 3) / 8;
         for (double s = 0; s <= 1; s += 0.08) {
            spawn(w, white, at.x + 2.6 * (Math.cos(a) * (1 - s) + Math.cos(b) * s), y, at.z + 2.6 * (Math.sin(a) * (1 - s) + Math.sin(b) * s));
         }
      }
   }

   private static void arrive(ServerPlayer player, Trip t) {
      MinecraftServer server = player.server;
      float yaw = player.getYRot();
      if (t.toAsgard) {
         ServerLevel asgard = AsgardRealm.ensure(server);
         if (asgard == null) {
            return;
         }
         if (player.level() == asgard) {
            return;
         }
         if (player.level().dimension() == Level.OVERWORLD) {
            PantheonSavedData data = PantheonSavedData.get(server);
            PantheonSavedData.PlayerData pd = data.getOrCreate(player.getUUID());
            pd.returnDim = Level.OVERWORLD.location().toString();
            pd.returnX = player.getX();
            pd.returnY = player.getY();
            pd.returnZ = player.getZ();
            data.setDirty();
         }
         t.toWorld = asgard;
         t.to = new Vec3(0.5, AsgardRealm.Y + 1, 38.5);
         yaw = 180.0F;
      } else {
         ServerLevel earth = server.overworld();
         PantheonSavedData.PlayerData pd = PantheonSavedData.get(server).getOrCreate(player.getUUID());
         t.toWorld = earth;
         if (pd.returnDim.equals(Level.OVERWORLD.location().toString())) {
            t.to = new Vec3(pd.returnX, pd.returnY, pd.returnZ);
         } else {
            int x = earth.getSharedSpawnPos().getX();
            int z = earth.getSharedSpawnPos().getZ();
            earth.getChunk(x >> 4, z >> 4);
            t.to = new Vec3(x + 0.5, earth.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z + 0.5);
         }
      }
      player.teleportTo(t.toWorld, t.to.x, t.to.y, t.to.z, yaw, 0.0F);
      player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, true, false));
      t.toWorld.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.5F);
   }

   public static void tick(MinecraftServer server) {
      // quem cai da ilha volta para a ponte
      ServerLevel asgard = server.getLevel(AsgardRealm.KEY);
      if (asgard != null) {
         for (ServerPlayer p : java.util.List.copyOf(asgard.players())) {
            if (p.getY() < 40) {
               p.fallDistance = 0;
               p.teleportTo(asgard, 0.5, AsgardRealm.Y + 1, 38.5, 180.0F, 0.0F);
            }
         }
      }
      Iterator<Map.Entry<UUID, Trip>> it = TRIPS.entrySet().iterator();
      while (it.hasNext()) {
         Map.Entry<UUID, Trip> e = it.next();
         ServerPlayer player = server.getPlayerList().getPlayer(e.getKey());
         Trip t = e.getValue();
         if (player == null || !player.isAlive()) {
            it.remove();
            continue;
         }
         t.age++;
         if (t.age < GO) {
            beam(t.fromWorld, t.from, t.age, Math.max(0.0, 36 - t.age * 2.0));
            if (t.age > 25) {
               player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 8, 3, true, false));
            }
         } else if (t.age == GO) {
            player.removeEffect(MobEffects.LEVITATION);
            mark(t.fromWorld, t.from);
            arrive(player, t);
            if (t.to == null) {
               it.remove();
            }
         } else if (t.age < GO + 40) {
            beam(t.toWorld, t.to, t.age, 0.0);
         } else if (t.age % 8 == 0) {
            mark(t.toWorld, t.to);
            mark(t.fromWorld, t.from);
         }
         if (t.age > GO + 180) {
            it.remove();
         }
      }
   }
}
