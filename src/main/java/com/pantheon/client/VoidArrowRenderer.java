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
      // mesmas transformacoes e formato da flecha vanilla
      pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(delta, e.yRotO, e.getYRot()) - 90.0F));
      pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(delta, e.xRotO, e.getXRot())));
      pose.mulPose(Axis.XP.rotationDegrees(45.0F));
      pose.scale(0.05625F, 0.05625F, 0.05625F);
      pose.translate(-4.0F, 0.0F, 0.0F);
      var c = buffers.getBuffer(RenderType.endPortal());
      String tex = "textures/entity/projectiles/arrow.png";
      for (int[] p : VanillaShape.pixels(tex, 5, 5, 10)) {   // traseira
         float z = -2 + p[0] * 0.8F, y = -2 + (p[1] - 5) * 0.8F;
         Quads.box(pose.last(), c, -7.05F, y, z, -6.95F, y + 0.8F, z + 0.8F);
      }
      var shaft = VanillaShape.pixels(tex, 16, 0, 5);
      for (int i = 0; i < 4; i++) {
         pose.mulPose(Axis.XP.rotationDegrees(90.0F));
         for (int[] p : shaft) {
            float x = -8 + p[0], y = -2 + p[1] * 0.8F;
            Quads.box(pose.last(), c, x, y, -0.05F, x + 1, y + 0.8F, 0.05F);
         }
      }
      pose.popPose();
   }

   @Override
   public ResourceLocation getTextureLocation(VoidArrowEntity e) {
      return ResourceLocation.fromNamespaceAndPath("pantheon", "textures/fx/white.png");
   }
}
