package com.pantheon.entity;

import com.pantheon.network.PantheonNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EternityEntity extends PathfinderMob {
   public EternityEntity(EntityType<? extends EternityEntity> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      this.setNoGravity(true);
      this.setNoAi(true);
   }

   public static AttributeSupplier.Builder attributes() {
      return Mob.createMobAttributes();
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.tickCount % 20 == 0
            && !this.level().getEntitiesOfClass(EternityEntity.class, this.getBoundingBox().inflate(4.0), e -> e.getId() < this.getId()).isEmpty()) {
         this.discard();
      }
   }

   @Override
   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (player instanceof ServerPlayer sp) {
         PantheonNetwork.openGodScreen(sp);
      }
      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }
}
