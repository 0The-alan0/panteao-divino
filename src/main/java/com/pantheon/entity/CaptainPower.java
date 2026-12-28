package com.pantheon.entity;

import com.pantheon.god.GodType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

// Poder especial do capitao, a cada 5 segundos em combate.
final class CaptainPower {
   static void use(ServerLevel world, ServantEntity captain) {
      LivingEntity target = captain.getTarget();
      if (target == null || !target.isAlive()) {
         return;
      }
      GodType god = captain.getGod();
      var at = target.position();
      EffectEntity.spawn(world, at, EffectEntity.WAVE, god.domain.accentColor & 0xFFFFFF, 25, 5.0F);
      for (LivingEntity t : world.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(4.0),
            e -> e == target || e instanceof net.minecraft.world.entity.monster.Enemy)) {
         t.hurt(world.damageSources().mobAttack(captain), 9.0F);
         switch (god.domain) {
            case SKY, ASGARD -> {
               LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(world);
               if (bolt != null) {
                  bolt.moveTo(t.position());
                  bolt.setVisualOnly(true);
                  world.addFreshEntity(bolt);
               }
            }
            case SUN, UNDERWORLD -> t.igniteForSeconds(6.0F);
            case WINTER -> {
               t.setTicksFrozen(400);
               t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
            }
            case OCEAN -> t.push(0.0, 0.9, 0.0);
            case DESERT -> t.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
            case MOON -> {
               t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
               Player owner = captain.getOwnerUuid() == null ? null : world.getPlayerByUUID(captain.getOwnerUuid());
               if (owner != null) {
                  owner.heal(3.0F);
               }
            }
            case COSMIC -> t.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 60, 2));
         }
      }
   }
}
