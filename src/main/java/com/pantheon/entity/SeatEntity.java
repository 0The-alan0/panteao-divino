package com.pantheon.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SeatEntity extends Entity {
   public SeatEntity(EntityType<? extends SeatEntity> type, Level world) {
      super(type, world);
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setInvisible(true);
      this.setInvulnerable(true);
   }

   protected void defineSynchedData(Builder builder) {
   }

   protected void readAdditionalSaveData(CompoundTag nbt) {
   }

   protected void addAdditionalSaveData(CompoundTag nbt) {
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && !this.isVehicle()) {
         this.discard();
      }
   }

   public Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
      return new Vec3(0.0, 0.35, 0.0);
   }

   protected void removePassenger(Entity passenger) {
      super.removePassenger(passenger);
      if (!this.level().isClientSide) {
         this.discard();
      }
   }
}
