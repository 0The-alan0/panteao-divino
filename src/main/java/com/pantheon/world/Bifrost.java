package com.pantheon.world;

import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.EffectEntity;
import com.pantheon.god.GodType;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

// Asgard usa o Bifrost. Os outros deuses abrem um buraco no chao e caem dentro.
public final class Bifrost {
   private static final Map<UUID, Trip> TRIPS = new HashMap<>();
   private static final Map<UUID, Integer> FALLING = new HashMap<>();
   private static final int GO = 45;

   private static final class Trip {
      GodType to;
      boolean rainbow;
      GameType mode;
      Vec3 from;
      int age;
   }

   // to == null significa voltar para a Terra
   public static void travel(ServerPlayer player, GodType to) {
      if (TRIPS.containsKey(player.getUUID()) || (to != null && player.level().dimension() == Realms.key(to))) {
         return;
      }
      Trip t = new Trip();
      t.to = to;
      GodType mine = PantheonSavedData.get(player.server).getOrCreate(player.getUUID()).god;
      t.rainbow = Realms.id(to != null ? to : mine).equals("asgard");
      t.from = player.position();
      TRIPS.put(player.getUUID(), t);
      ServerLevel w = player.serverLevel();
      if (t.rainbow) {
         EffectEntity.spawn(w, t.from, EffectEntity.BEAM, 0, GO + 8, 1.8F);
         EffectEntity.spawn(w, t.from, EffectEntity.MARK, 0, 260, 4.5F);
         w.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 2.0F, 1.4F);
      } else {
         EffectEntity.spawn(w, t.from, EffectEntity.PORTAL, color(to != null ? to : mine), GO + 20, 3.0F);
         w.playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRIGGER, SoundSource.PLAYERS, 0.6F, 1.4F);
         w.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0F, 0.6F);
      }
   }

   private static int color(GodType g) {
      return g == GodType.HADES || g == GodType.HEFESTO ? 0xFF6010 : g.domain.accentColor & 0xFFFFFF;
   }

   // se o jogador sair no meio da queda, volta ao modo de jogo normal
   public static void cancel(ServerPlayer player) {
      Trip t = TRIPS.remove(player.getUUID());
      if (t != null && t.mode != null) {
         player.setGameMode(t.mode);
      }
   }

   private static void arrive(ServerPlayer player, Trip trip) {
      GodType dest = trip.to;
      MinecraftServer server = player.server;
      PantheonSavedData data = PantheonSavedData.get(server);
      PantheonSavedData.PlayerData pd = data.getOrCreate(player.getUUID());
      ServerLevel world;
      Vec3 at;
      float yaw = player.getYRot();
      if (dest != null) {
         world = Realms.ensure(server, dest);
         if (world == null) {
            return;
         }
         if (player.level().dimension() == Level.OVERWORLD) {
            pd.returnDim = Level.OVERWORLD.location().toString();
            pd.returnX = trip.from.x;
            pd.returnY = trip.from.y;
            pd.returnZ = trip.from.z;
            data.setDirty();
         }
         at = new Vec3(0.5, Realms.floor(dest) + 1, dest == GodType.ETERNITY ? 6.5 : 38.5);
         yaw = 180.0F;
      } else {
         world = server.overworld();
         if (pd.returnDim.equals(Level.OVERWORLD.location().toString())) {
            at = new Vec3(pd.returnX, pd.returnY, pd.returnZ);
         } else {
            int x = world.getSharedSpawnPos().getX();
            int z = world.getSharedSpawnPos().getZ();
            world.getChunk(x >> 4, z >> 4);
            at = new Vec3(x + 0.5, world.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z + 0.5);
         }
      }
      // pelo buraco o jogador cai do alto; pelo Bifrost chega no chao
      double height = trip.rainbow ? 0.0 : 30.0;
      player.teleportTo(world, at.x, at.y + height, at.z, yaw, trip.rainbow ? 0.0F : 40.0F);
      player.fallDistance = 0.0F;
      FALLING.put(player.getUUID(), 160);
      if (trip.rainbow) {
         EffectEntity.spawn(world, at, EffectEntity.BEAM, 0, 40, 1.8F);
         EffectEntity.spawn(world, at, EffectEntity.MARK, 0, 260, 4.5F);
         world.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.5F);
      } else {
         int c = color(dest != null ? dest : pd.god);
         EffectEntity.spawn(world, at.add(0, height + 2.0, 0), EffectEntity.PORTAL, c, 40, 3.0F);
         EffectEntity.spawn(world, at, EffectEntity.MARK, c, 160, 3.5F);
      }
   }

   public static void tick(MinecraftServer server) {
      // quem cai de uma ilha volta para a ponte
      for (ServerLevel w : server.getAllLevels()) {
         if (Realms.isRealm(w.dimension())) {
            for (ServerPlayer p : java.util.List.copyOf(w.players())) {
               if (p.getY() < 30 && !w.dimension().location().getPath().endsWith("cosmic")) {
                  p.fallDistance = 0;
                  p.teleportTo(w, 0.5, Realms.Y + 1, 38.5, 180.0F, 0.0F);
               }
            }
         }
      }
      // sem dano de queda na chegada
      FALLING.entrySet().removeIf(e -> {
         ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
         if (p == null) {
            return true;
         }
         p.fallDistance = 0.0F;
         e.setValue(e.getValue() - 1);
         return e.getValue() <= 0 || (e.getValue() < 140 && p.onGround());
      });
      Iterator<Map.Entry<UUID, Trip>> it = TRIPS.entrySet().iterator();
      while (it.hasNext()) {
         Map.Entry<UUID, Trip> e = it.next();
         ServerPlayer player = server.getPlayerList().getPlayer(e.getKey());
         Trip t = e.getValue();
         if (player == null) {
            it.remove();
            continue;
         }
         t.age++;
         if (t.rainbow) {
            if (t.age > 22 && t.age < GO) {
               player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 8, 4, true, false));
            }
         } else {
            player.serverLevel().sendParticles(ParticleTypes.FLAME, t.from.x, t.from.y + 0.2, t.from.z, 14, 1.2, 0.1, 1.2, 0.02);
            if (t.age == 16) {
               t.mode = player.gameMode.getGameModeForPlayer();
               player.setGameMode(GameType.SPECTATOR);
            }
            if (t.age > 16 && t.age < GO) {
               player.teleportTo(t.from.x, t.from.y - (t.age - 16) * 0.11, t.from.z);
            }
         }
         if (t.age >= GO) {
            player.removeEffect(MobEffects.LEVITATION);
            if (t.mode != null) {
               player.setGameMode(t.mode);
               t.mode = null;
            }
            it.remove();
            arrive(player, t);
         }
      }
   }
}
