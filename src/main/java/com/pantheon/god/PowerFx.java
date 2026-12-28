package com.pantheon.god;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Aneis que se expandem e espirais, nas cores de cada deus.
public final class PowerFx {
   private static final List<Fx> ACTIVE = new ArrayList<>();

   private static final class Fx {
      final ServerLevel world;
      final Vec3 at;
      final GodType god;
      final float size;
      int age;

      Fx(ServerLevel world, Vec3 at, GodType god, float size) {
         this.world = world;
         this.at = at;
         this.god = god;
         this.size = size;
      }
   }

   public static void start(ServerPlayer player, GodType god, int level) {
      int rgb = god.domain.accentColor & 0xFFFFFF;
      if (god == GodType.ETERNITY) {
         com.pantheon.entity.EffectEntity.spawn(player.serverLevel(), player.position(), com.pantheon.entity.EffectEntity.COSMOS, rgb, 60, 28.0F);
      } else {
         com.pantheon.entity.EffectEntity.spawn(player.serverLevel(), player.position(), com.pantheon.entity.EffectEntity.WAVE, rgb, 30, 9.0F + level / 4.0F);
         com.pantheon.entity.EffectEntity.spawn(player.serverLevel(), player.position(), com.pantheon.entity.EffectEntity.MARK, rgb, 50, 3.5F);
      }
      ACTIVE.add(new Fx(player.serverLevel(), player.position(), god, 0.8F + level / 25.0F));
   }

   private static DustParticleOptions dust(int rgb, float size) {
      return new DustParticleOptions(new Vector3f((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F), size);
   }

   public static void tick() {
      Iterator<Fx> it = ACTIVE.iterator();
      while (it.hasNext()) {
         Fx f = it.next();
         DustParticleOptions main = dust(f.god.domain.accentColor, 1.6F * f.size);
         DustParticleOptions white = dust(0xFFFFFF, 1.0F * f.size);
         double r = 0.8 + f.age * 0.45;
         for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40.0;
            f.world.sendParticles(i % 4 == 0 ? white : main, f.at.x + Math.cos(a) * r, f.at.y + 0.2, f.at.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
         }
         for (int i = 0; i < 4; i++) {
            double a = f.age * 0.5 + Math.PI * i / 2.0;
            double h = f.age * 0.22;
            f.world.sendParticles(main, f.at.x + Math.cos(a) * 1.4, f.at.y + h, f.at.z + Math.sin(a) * 1.4, 3, 0.05, 0.05, 0.05, 0);
            f.world.sendParticles(f.god.domain.domainParticle(), f.at.x + Math.cos(-a) * 2.0, f.at.y + h, f.at.z + Math.sin(-a) * 2.0, 2, 0.1, 0.1, 0.1, 0.02);
         }
         if (f.age == 0) {
            f.world.sendParticles(ParticleTypes.FLASH, f.at.x, f.at.y + 1.5, f.at.z, 1, 0, 0, 0, 0);
         }
         if (++f.age >= 20) {
            it.remove();
         }
      }
   }
}
