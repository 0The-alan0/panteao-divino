package com.pantheon.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Planeta arremessado pela Eternidade: voa reto e explode sem quebrar blocos.
public class PlanetEntity extends Projectile {
   private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(PlanetEntity.class, EntityDataSerializers.INT);

   public PlanetEntity(EntityType<? extends PlanetEntity> type, Level level) {
      super(type, level);
   }

   public PlanetEntity(Level level, LivingEntity owner, int kind) {
      this(ModEntities.PLANET, level);
      this.setOwner(owner);
      this.setPos(owner.getX(), owner.getEyeY() - 0.5, owner.getZ());
      this.entityData.set(KIND, kind % 4);
   }

   public int kind() {
      return this.entityData.get(KIND);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(KIND, 0);
   }

   @Override
   public void tick() {
      super.tick();
      HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
      Vec3 v = this.getDeltaMovement();
      this.setPos(this.getX() + v.x, this.getY() + v.y, this.getZ() + v.z);
      if (this.level() instanceof ServerLevel world && (hit.getType() != HitResult.Type.MISS || this.tickCount > 60)) {
         world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY(), this.getZ(), 1, 0, 0, 0, 0);
         world.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.5F, 0.8F);
         for (LivingEntity t : world.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0), e -> e != this.getOwner() && e.isAlive())) {
            t.hurt(world.damageSources().indirectMagic(this, this.getOwner()), 30.0F);
         }
         this.discard();
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
   }
}
