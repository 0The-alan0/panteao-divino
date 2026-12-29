package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pantheon.entity.PlanetEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class PlanetRenderer extends EntityRenderer<PlanetEntity> {
   public PlanetRenderer(EntityRendererProvider.Context ctx) {
      super(ctx);
   }

   @Override
   public void render(PlanetEntity e, float yaw, float delta, PoseStack pose, MultiBufferSource buffers, int light) {
      pose.pushPose();
      pose.translate(0.0F, 0.8F, 0.0F);
      pose.mulPose(Axis.YP.rotationDegrees((e.tickCount + delta) * 12.0F));
      Quads.sphere(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(this.getTextureLocation(e))), 1.0F, 0xFFFFFF, 255);
      pose.popPose();
   }

   @Override
   public ResourceLocation getTextureLocation(PlanetEntity e) {
      return ResourceLocation.fromNamespaceAndPath("pantheon", "textures/fx/planet" + e.kind() + ".png");
   }
}
