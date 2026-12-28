package com.pantheon.entity;

import com.pantheon.god.GodType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class CitizenEntity extends PathfinderMob {
   private static final EntityDataAccessor<String> GOD = SynchedEntityData.defineId(CitizenEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(CitizenEntity.class, EntityDataSerializers.INT);

   public CitizenEntity(EntityType<? extends CitizenEntity> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
   }

   public static AttributeSupplier.Builder attributes() {
      return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.MAX_HEALTH, 20.0);
   }

   public void dress(GodType god, int look) {
      this.entityData.set(GOD, god.id);
      this.entityData.set(LOOK, look);
   }

   public String godId() {
      return this.entityData.get(GOD);
   }

   public int look() {
      return this.entityData.get(LOOK);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(GOD, "zeus");
      builder.define(LOOK, 0);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.8));
      this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
   }

   @Override
   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (!this.level().isClientSide && player.getItemInHand(hand).isEmpty()) {
         player.displayClientMessage(Component.literal("Que os deuses te abençoem, viajante!"), true);
         return InteractionResult.SUCCESS;
      }
      return InteractionResult.PASS;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putString("God", this.godId());
      nbt.putInt("Look", this.look());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.entityData.set(GOD, nbt.getString("God"));
      this.entityData.set(LOOK, nbt.getInt("Look"));
   }
}
