package com.pantheon.item;

import com.pantheon.entity.ThrownWeaponEntity;
import com.pantheon.god.GodType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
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
            case GOLEM:
               this.push(attacker, target, 1.5);
               break;
            case BLAZE:
               target.igniteForSeconds(6.0F);
               break;
            case ENDERMAN:
               target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30, 1));
               break;
            case STEVE:
               target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
               break;
            case ALEX:
               this.push(attacker, target, 1.0);
               attacker.heal(2.0F);
               break;
            case SAMSARA:
               if (this == ModItems.SAMSARA_LIFE_WEAPON) {
                  attacker.heal(6.0F);
               } else {
                  target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WITHER, 100, 2));
                  attacker.heal(3.0F);
               }
               break;
            case SKADI:
               target.setTicksFrozen(300);
               break;
            case QUIONE:
               target.setTicksFrozen(300);
               target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
               break;
            case BOREAS:
               this.push(attacker, target, 1.8);
               target.setTicksFrozen(200);
               break;
            case ATENA:
               attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
               break;
            case HERMES:
               attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 2));
               break;
            case HEFESTO:
               target.igniteForSeconds(6.0F);
               break;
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

   // se o arco foi interrompido, volta a ser espada
   @Override
   public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
      if (this.god == GodType.ETERNITY && entity instanceof LivingEntity l && l.getUseItem() != stack && !level.isClientSide) {
         stack.remove(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
      }
   }

   private boolean canThrow() {
      return this.god == GodType.THOR || this.god == GodType.POSEIDON || this.god == GodType.ODIN
         || this.god == GodType.ZEUS || this.god == GodType.KHONSHU || this.god == GodType.SKADI
         || this.god == GodType.ATENA || this.god == GodType.HEFESTO;
   }

   private static final java.util.Set<java.util.UUID> FLYING = new java.util.HashSet<>();

   // Segurar o clique direito mira; soltar arremessa. Com Shift, o Mjolnir voa.
   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (this.god == GodType.ETERNITY && !player.isShiftKeyDown()) {
         stack.set(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(1));
         player.startUsingItem(hand);
         return InteractionResultHolder.consume(stack);
      }
      boolean fly = this.god == GodType.THOR && player.isShiftKeyDown();
      if (!fly && (!(this.canThrow() || this.god == GodType.ETERNITY) || player.getCooldowns().isOnCooldown(this))) {
         return InteractionResultHolder.pass(stack);
      }
      if (fly) {
         FLYING.add(player.getUUID());
      } else {
         FLYING.remove(player.getUUID());
      }
      if (this.god == GodType.ETERNITY) {   // mirando: vira tridente
         stack.set(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(2));
      }
      player.startUsingItem(hand);
      return InteractionResultHolder.consume(stack);
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity user) {
      return 72000;
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      if (this.god == GodType.ETERNITY) {
         var mode = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
         return mode != null && mode.value() == 1 ? UseAnim.BOW : UseAnim.SPEAR;
      }
      return this.canThrow() ? UseAnim.SPEAR : UseAnim.NONE;
   }

   @Override
   public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
      if (this.god == GodType.THOR && FLYING.contains(user.getUUID())) {
         user.setDeltaMovement(user.getLookAngle().scale(1.3));
         user.fallDistance = 0.0F;
         if (level instanceof ServerLevel world) {
            world.sendParticles(ParticleTypes.ELECTRIC_SPARK, user.getX(), user.getY() + 0.5, user.getZ(), 8, 0.3, 0.3, 0.3, 0.05);
         }
      }
   }

   @Override
   public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int remaining) {
      var mode = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
      if (this.god == GodType.ETERNITY && mode != null && mode.value() == 1) {
         stack.remove(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
         if (!level.isClientSide && this.getUseDuration(stack, user) - remaining >= 5) {
            var arrow = new com.pantheon.entity.VoidArrowEntity(level, user, false);
            arrow.shootFromRotation(user, user.getXRot(), user.getYRot(), 0.0F, 3.0F, 0.0F);
            level.addFreshEntity(arrow);
            level.playSound(null, user.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.7F);
         }
         return;
      }
      if (this.god == GodType.ETERNITY) {
         stack.remove(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
      }
      if (FLYING.contains(user.getUUID())) {
         if (!level.isClientSide) {
            user.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0));
         }
         return;
      }
      if (!(user instanceof Player player) || !(this.canThrow() || this.god == GodType.ETERNITY) || this.getUseDuration(stack, user) - remaining < 6) {
         return;
      }
      if (!level.isClientSide) {
         ThrownWeaponEntity thrown = new ThrownWeaponEntity(level, player);
         thrown.setItem(stack.copyWithCount(1));
         thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.0F, 0.0F);
         level.addFreshEntity(thrown);
         level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
         stack.shrink(1);
      }
      player.getCooldowns().addCooldown(this, 10);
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
