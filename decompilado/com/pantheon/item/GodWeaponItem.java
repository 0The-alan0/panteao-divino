package com.pantheon.item;

import com.pantheon.god.GodType;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.phys.Vec3;

public class GodWeaponItem extends SwordItem {
   public final GodType god;
   private final String specialEffectDesc;

   public GodWeaponItem(GodType god, int bonusDamage, float attackSpeed, String specialEffectDesc, Properties settings) {
      super(Tiers.NETHERITE, settings.attributes(SwordItem.createAttributes(Tiers.NETHERITE, bonusDamage, attackSpeed)));
      this.god = god;
      this.specialEffectDesc = specialEffectDesc;
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (!attacker.level().isClientSide && attacker.level() instanceof ServerLevel sw) {
         sw.sendParticles(this.god.domain.domainParticle(), target.getX(), target.getY(0.5), target.getZ(), 8, 0.3, 0.4, 0.3, 0.04);
         switch (this.god) {
            case ANUBIS:
               target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));
               target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
               break;
            case SETH:
               this.push(attacker, target, 1.3);
               target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
               break;
            case KHONSHU:
               attacker.heal(2.0F);
               target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
               break;
            case ARTEMIS:
               target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
               attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1));
               break;
            case RA:
               target.igniteForSeconds(5.0F);
               break;
            case APOLO:
               attacker.heal(2.5F);
               target.igniteForSeconds(3.0F);
               break;
            case POSEIDON:
               this.push(attacker, target, 1.4);
               sw.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 1.0, target.getZ(), 18, 0.4, 0.4, 0.4, 0.15);
               if (sw.isRaining() || target.isInWater()) {
                  this.spawnLightning(sw, target);
               }
               break;
            case SOBEK:
               this.push(attacker, target, 1.2);
               attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0));
               break;
            case ZEUS:
            case THOR:
               this.spawnLightning(sw, target);
               break;
            case ODIN:
               this.spawnLightning(sw, target);
               target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
               target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
               break;
            case LOKI:
               target.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1));
               target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
               attacker.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0, false, false));
               break;
            case HADES:
               target.addEffect(new MobEffectInstance(MobEffects.WITHER, 140, 1));
               target.igniteForSeconds(5.0F);
               attacker.heal(2.5F);
               break;
            case ARES:
               attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 2));
         }
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   private void push(LivingEntity attacker, LivingEntity target, double strength) {
      Vec3 dir = target.position().subtract(attacker.position()).normalize().scale(strength);
      target.push(dir.x, 0.38, dir.z);
      target.hurtMarked = true;
   }

   private void spawnLightning(ServerLevel world, LivingEntity target) {
      LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(world);
      if (bolt != null) {
         bolt.moveTo(target.getX(), target.getY(), target.getZ());
         bolt.setVisualOnly(true);
         world.addFreshEntity(bolt);
         target.hurt(world.damageSources().lightningBolt(), 4.0F);
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      tooltip.add(Component.literal("Arma divina de " + this.god.displayName).withStyle(ChatFormatting.GOLD));
      tooltip.add(Component.literal(this.specialEffectDesc).withStyle(ChatFormatting.AQUA));
   }
}
