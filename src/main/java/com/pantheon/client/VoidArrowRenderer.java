package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pantheon.entity.VoidArrowEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class VoidArrowRenderer extends EntityRenderer<VoidArrowEntity> {
   public VoidArrowRenderer(EntityRendererProvider.Context ctx) {
      super(ctx);
   }

   @Override
   public void render(VoidArrowEntity e, float yaw, float delta, PoseStack pose, MultiBufferSource buffers, int light) {
      pose.pushPose();
      pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(delta, e.yRotO, e.getYRot())));
      pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(delta, e.xRotO, e.getXRot())));
      var c = buffers.getBuffer(RenderType.endPortal());
      Quads.box(pose.last(), c, -0.03F, -0.03F, -0.6F, 0.03F, 0.03F, 0.5F);
      Quads.box(pose.last(), c, -0.1F, -0.02F, 0.35F, 0.1F, 0.02F, 0.6F);
      Quads.box(pose.last(), c, -0.12F, -0.015F, -0.65F, 0.12F, 0.015F, -0.45F);
      Quads.box(pose.last(), c, -0.015F, -0.12F, -0.65F, 0.015F, 0.12F, -0.45F);
      pose.popPose();
   }

   @Override
   public ResourceLocation getTextureLocation(VoidArrowEntity e) {
      return ResourceLocation.fromNamespaceAndPath("pantheon", "textures/fx/white.png");
   }
}
