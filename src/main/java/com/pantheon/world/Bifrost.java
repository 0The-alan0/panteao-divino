package com.pantheon.world;

import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.EffectEntity;
import com.pantheon.god.GodDomain;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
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

// Faixa de luz desce, leva o jogador, some e deixa a marca no chao.
public final class Bifrost {
   private static final Map<UUID, Trip> TRIPS = new HashMap<>();
   private static final int GO = 45;

   private record Trip(GodDomain to, int[] age) {
   }

   // to == null significa voltar para a Terra
   public static void travel(ServerPlayer player, GodDomain to) {
      if (TRIPS.containsKey(player.getUUID()) || (to != null && player.level().dimension() == Realms.key(to))) {
         return;
      }
      TRIPS.put(player.getUUID(), new Trip(to, new int[1]));
      effects(player.serverLevel(), player.position(), color(to), GO + 8);
      player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 2.0F, 1.4F);
      player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 2.0F, 0.8F);
   }

   private static int color(GodDomain to) {
      return to == null || to == GodDomain.ASGARD ? 0 : to.accentColor & 0xFFFFFF;
   }

   private static void effects(ServerLevel w, Vec3 at, int color, int beamLife) {
      EffectEntity.spawn(w, at, EffectEntity.BEAM, color, beamLife, 1.8F);
      EffectEntity.spawn(w, at, EffectEntity.MARK, color, 260, 4.5F);
   }

   private static void arrive(ServerPlayer player, GodDomain dest) {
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
            pd.returnX = player.getX();
            pd.returnY = player.getY();
            pd.returnZ = player.getZ();
            data.setDirty();
         }
         at = new Vec3(0.5, Realms.floor(dest) + 1, dest == GodDomain.COSMIC ? 6.5 : 38.5);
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
      player.teleportTo(world, at.x, at.y, at.z, yaw, 0.0F);
      player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, true, false));
      effects(world, at, color(dest), 40);
      world.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.5F);
   }

   public static void tick(MinecraftServer server) {
      // quem cai de uma ilha volta para a ponte
      for (ServerLevel w : server.getAllLevels()) {
         if (Realms.isRealm(w.dimension())) {
            for (ServerPlayer p : java.util.List.copyOf(w.players())) {
               if (p.getY() < 40 && !w.dimension().location().getPath().endsWith("cosmic")) {
                  p.fallDistance = 0;
                  p.teleportTo(w, 0.5, Realms.Y + 1, 38.5, 180.0F, 0.0F);
               }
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
         int age = ++t.age()[0];
         if (age > 22 && age < GO) {
            player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 8, 4, true, false));
         } else if (age >= GO) {
            player.removeEffect(MobEffects.LEVITATION);
            it.remove();
            arrive(player, t.to());
         }
      }
   }
}
