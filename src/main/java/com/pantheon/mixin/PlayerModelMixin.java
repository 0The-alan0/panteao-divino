package com.pantheon.mixin;

import com.pantheon.item.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public class PlayerModelMixin {
   @Shadow @Final public ModelPart rightSleeve;

   @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
   private void pantheon$arm(LivingEntity e, float a, float b, float c, float d, float f, CallbackInfo ci) {
      if (e.isUsingItem() && e.getUseItem().is(ModItems.THOR_WEAPON) && e.isShiftKeyDown() && !e.onGround()) {
         HumanoidModel<?> m = (HumanoidModel<?>) (Object) this;
         m.rightArm.xRot = (float) -Math.PI;
         m.rightArm.yRot = 0.0F;
         m.rightArm.zRot = 0.0F;
         m.leftArm.xRot = 0.0F;
         m.rightLeg.xRot = 0.0F;
         m.leftLeg.xRot = 0.0F;
         this.rightSleeve.copyFrom(m.rightArm);
      }
   }
}
