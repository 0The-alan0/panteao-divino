package com.pantheon.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// Efeito visual desenhado em 3D (faixa, marca, onda, explosao cosmica).
public class EffectEntity extends Entity {
   public static final int BEAM = 0, MARK = 1, WAVE = 2, COSMOS = 3, PORTAL = 4;
   private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(EffectEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(EffectEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(EffectEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(EffectEntity.class, EntityDataSerializers.FLOAT);

   public EffectEntity(EntityType<? extends EffectEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   // color 0 = arco-iris
   public static void spawn(ServerLevel world, Vec3 at, int kind, int color, int life, float size) {
      EffectEntity e = ModEntities.EFFECT.create(world);
      if (e != null) {
         e.setPos(at.x, at.y, at.z);
         e.entityData.set(KIND, kind);
         e.entityData.set(COLOR, color);
         e.entityData.set(LIFE, life);
         e.entityData.set(SIZE, size);
         world.addFreshEntity(e);
      }
   }

   public int kind() { return this.entityData.get(KIND); }
   public int color() { return this.entityData.get(COLOR); }
   public int life() { return this.entityData.get(LIFE); }
   public float size() { return this.entityData.get(SIZE); }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(KIND, 0);
      builder.define(COLOR, 0);
      builder.define(LIFE, 20);
      builder.define(SIZE, 1.0F);
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.tickCount > this.life()) {
         this.discard();
      }
   }

   @Override
   public boolean shouldBeSaved() { return false; }

   @Override
   protected void readAdditionalSaveData(CompoundTag nbt) {}

   @Override
   protected void addAdditionalSaveData(CompoundTag nbt) {}
}
