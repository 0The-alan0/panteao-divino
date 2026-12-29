package com.pantheon.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Flecha do Vazio: ao acertar alguem, uma chuva de flechas cai em cima e tudo pega fogo.
public class VoidArrowEntity extends Projectile {
   private boolean rain;

   public VoidArrowEntity(EntityType<? extends VoidArrowEntity> type, Level level) {
      super(type, level);
   }

   public VoidArrowEntity(Level level, LivingEntity owner, boolean rain) {
      this(ModEntities.VOID_ARROW, level);
      this.setOwner(owner);
      this.setPos(owner.getX(), owner.getEyeY() - 0.15, owner.getZ());
      this.rain = rain;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
   }

   @Override
   public void tick() {
      super.tick();
      HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
      Vec3 v = this.getDeltaMovement();
      this.setPos(this.getX() + v.x, this.getY() + v.y, this.getZ() + v.z);
      this.setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
      this.setXRot((float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
      if (!(this.level() instanceof ServerLevel world)) {
         return;
      }
      world.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY(), this.getZ(), 2, 0.05, 0.05, 0.05, 0.01);
      if (hit instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity target) {
         target.invulnerableTime = 0;
         target.hurt(world.damageSources().indirectMagic(this, this.getOwner()), this.rain ? 4.0F : 14.0F);
         target.igniteForSeconds(6.0F);
         if (!this.rain) {
            for (int i = 0; i < 18; i++) {
               VoidArrowEntity a = new VoidArrowEntity(world, (LivingEntity) this.getOwner(), true);
               a.setPos(target.getX() + this.random.nextGaussian() * 1.2, target.getY() + 9 + this.random.nextDouble() * 6,
                  target.getZ() + this.random.nextGaussian() * 1.2);
               a.setDeltaMovement(0, -1.1, 0);
               world.addFreshEntity(a);
            }
         }
         this.discard();
      } else if (hit.getType() != HitResult.Type.MISS || this.tickCount > 80) {
         this.discard();
      }
   }
}
