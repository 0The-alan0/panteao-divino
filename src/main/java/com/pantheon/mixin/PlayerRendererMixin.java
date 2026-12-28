package com.pantheon.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pantheon.item.ModItems;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {
   @Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", at = @At("TAIL"))
   private void pantheon$fly(AbstractClientPlayer p, PoseStack pose, float bob, float yaw, float delta, float scale, CallbackInfo ci) {
      if (p.isUsingItem() && p.getUseItem().is(ModItems.THOR_WEAPON) && p.isShiftKeyDown() && !p.onGround()) {
         pose.translate(0.0F, 0.9F, 0.0F);
         pose.mulPose(Axis.XP.rotationDegrees(-90.0F - p.getViewXRot(delta)));
         pose.translate(0.0F, -0.9F, 0.0F);
      }
   }
}
