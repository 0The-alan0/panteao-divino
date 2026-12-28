package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pantheon.entity.EternityEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class EternityRenderer extends HumanoidMobRenderer<EternityEntity, HumanoidModel<EternityEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("pantheon", "textures/entity/eternity.png");

   public EternityRenderer(EntityRendererProvider.Context ctx) {
      super(ctx, new Sitting(ctx.bakeLayer(ModelLayers.PLAYER)), 0.0F);
   }

   private static class Sitting extends HumanoidModel<EternityEntity> {
      Sitting(ModelPart root) {
         super(root);
      }

      @Override
      public void setupAnim(EternityEntity e, float swing, float amount, float age, float headYaw, float headPitch) {
         this.riding = true;
         super.setupAnim(e, swing, amount, age, headYaw, headPitch);
         this.hat.visible = false;
      }
   }

   @Override
   protected RenderType getRenderType(EternityEntity e, boolean visible, boolean translucent, boolean glowing) {
      return RenderType.endPortal();
   }

   @Override
   public void render(EternityEntity e, float yaw, float delta, PoseStack pose, MultiBufferSource buffers, int light) {
      super.render(e, yaw, delta, pose, buffers, light);
      float age = e.tickCount + delta;
      // planetas em orbita
      for (int i = 0; i < 4; i++) {
         pose.pushPose();
         pose.translate(0.0F, 5.0F + i * 2.4F, 0.0F);
         pose.mulPose(Axis.YP.rotationDegrees(age * (0.6F + i * 0.2F) + i * 95));
         pose.translate(7.0F + i * 1.2F, 0.0F, 0.0F);
         pose.mulPose(Axis.YP.rotationDegrees(age * 2.0F));
         ResourceLocation planet = ResourceLocation.fromNamespaceAndPath("pantheon", "textures/fx/planet" + i + ".png");
         Quads.sphere(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(planet)), 0.7F + (i % 3) * 0.35F, 0xFFFFFF, 255);
         pose.popPose();
      }
      // aureola
      pose.pushPose();
      pose.translate(0.0F, 12.5F, 0.0F);
      pose.mulPose(Axis.XP.rotationDegrees(90.0F));
      pose.mulPose(Axis.YP.rotationDegrees(age));
      Quads.flat(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(
         ResourceLocation.fromNamespaceAndPath("pantheon", "textures/fx/mark.png"))), 4.0F, 0.0F, 0xC0A0FF, 220);
      pose.popPose();
   }

   @Override
   public ResourceLocation getTextureLocation(EternityEntity entity) {
      return TEXTURE;
   }

   @Override
   protected void scale(EternityEntity entity, PoseStack matrices, float delta) {
      matrices.scale(9.0F, 9.0F, 9.0F);
      matrices.translate(0.0F, 0.62F, 0.0F);
   }
}
