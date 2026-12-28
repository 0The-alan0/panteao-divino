package com.pantheon.entity;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import com.pantheon.god.GodType;
import com.pantheon.item.GodWeaponItem;
import com.pantheon.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

// A arma sai da mao de verdade. Ela sempre volta ao dono ou cai como item, para nunca sumir.
public class ThrownWeaponEntity extends ThrowableItemProjectile {
   private static final int MAX_OUT = 20;
   private boolean returning;

   public ThrownWeaponEntity(EntityType<? extends ThrownWeaponEntity> type, Level level) {
      super(type, level);
   }

   public ThrownWeaponEntity(Level level, LivingEntity owner) {
      super(ModEntities.THROWN_WEAPON, owner, level);
   }

   protected Item getDefaultItem() {
      return ModItems.THOR_WEAPON;
   }

   protected double getDefaultGravity() {
      return 0.0;
   }

   public void tick() {
      super.tick();
      if (this.level() instanceof ServerLevel world) {
         if (this.getItem().getItem() instanceof GodWeaponItem weapon) {
            world.sendParticles(weapon.god.domain.domainParticle(), this.getX(), this.getY(), this.getZ(), 3, 0.1, 0.1, 0.1, 0.01);
         }
         world.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
         Entity owner = this.getOwner();
         if (!(owner instanceof Player player) || !owner.isAlive() || owner.level() != world || this.tickCount > 200) {
            this.spawnAtLocation(this.getItem().copy());
            this.discard();
            return;
         }
         if (this.tickCount >= MAX_OUT) {
            this.returning = true;
         }
         if (this.returning) {
            Vec3 back = player.getEyePosition().subtract(this.position());
            if (back.length() < 2.2) {
               this.giveBack(player);
               return;
            }
            this.noPhysics = true;
            this.setDeltaMovement(back.normalize().scale(1.6));
            this.hasImpulse = true;
         }
      }
   }

   private void giveBack(Player player) {
      ItemStack stack = this.getItem().copy();
      if (player.getMainHandItem().isEmpty()) {
         player.setItemInHand(InteractionHand.MAIN_HAND, stack);
      } else if (!player.getInventory().add(stack)) {
         player.drop(stack, false);
      }
      this.level().playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RETURN, player.getSoundSource(), 1.0F, 1.0F);
      this.discard();
   }

   @Override
   protected void onBelowWorld() {
      this.returning = true;
      if (this.getOwner() instanceof Player player) {
         this.giveBack(player);
      }
   }

   protected void onHitEntity(EntityHitResult hit) {
      Entity owner = this.getOwner();
      if (this.level() instanceof ServerLevel world && !this.returning && hit.getEntity() != owner && hit.getEntity() instanceof LivingEntity target
            && owner instanceof LivingEntity attacker && this.getItem().getItem() instanceof GodWeaponItem weapon) {
         target.hurt(world.damageSources().thrown(this, attacker), 12.0F);
         weapon.hurtEnemy(this.getItem(), target, attacker);
         GodType god = weapon.god;
         if (god == GodType.POSEIDON) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(world);
            if (bolt != null) {
               bolt.moveTo(target.position());
               bolt.setVisualOnly(true);
               world.addFreshEntity(bolt);
            }
         }
         this.returning = true;
      }
   }

   protected void onHitBlock(BlockHitResult hit) {
      if (!this.returning) {
         super.onHitBlock(hit);
         this.returning = true;
      }
   }
}
