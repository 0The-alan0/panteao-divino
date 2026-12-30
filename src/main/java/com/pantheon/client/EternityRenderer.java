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
      this.addLayer(new net.minecraft.client.renderer.entity.layers.RenderLayer<EternityEntity, HumanoidModel<EternityEntity>>(this) {
         @Override
         public void render(PoseStack pose, MultiBufferSource buffers, int light, EternityEntity e, float a, float b, float c, float d, float f, float g) {
            GodArmor.eyes(pose, buffers, this.getParentModel().head, net.minecraft.world.item.ItemStack.EMPTY, com.pantheon.god.GodType.ETERNITY);
         }
      });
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
      aura(pose, buffers, e.tickCount + delta);
   }

   // planetas e aureola, iguais no ser do trono e no jogador
   static void aura(PoseStack pose, MultiBufferSource buffers, float age) {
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
      // aureola com o mesmo efeito do portal do End
      pose.pushPose();
      pose.translate(0.0F, 12.5F, 0.0F);
      var portal = buffers.getBuffer(RenderType.endPortal());
      pose.mulPose(Axis.XP.rotationDegrees(90.0F));
      pose.mulPose(Axis.YP.rotationDegrees(age));
      ring(pose, portal, 3.8F, 0.18F, 48);
      ring(pose, portal, 2.9F, 0.11F, 40);
      for (int i = 0; i < 16; i++) {   // runas
         pose.pushPose();
         pose.mulPose(Axis.YP.rotationDegrees(i * 22.5F));
         Quads.box(pose.last(), portal, -0.09F, -0.05F, 3.1F, 0.09F, 0.05F, 3.55F);
         Quads.box(pose.last(), portal, -0.22F, -0.05F, i % 2 == 0 ? 3.15F : 3.4F, 0.22F, 0.05F, i % 2 == 0 ? 3.27F : 3.52F);
         pose.popPose();
      }
      for (int i = 0; i < 5; i++) {   // estrela
         pose.pushPose();
         pose.mulPose(Axis.YP.rotationDegrees(i * 72.0F));
         Quads.box(pose.last(), portal, -2.69F, -0.05F, 0.80F, 2.69F, 0.05F, 0.96F);
         pose.popPose();
      }
      pose.popPose();
   }

   private static void ring(PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer c, float r, float w, int n) {
      float half = (float) (Math.PI * (r + w) / n);
      for (int i = 0; i < n; i++) {
         pose.pushPose();
         pose.mulPose(Axis.YP.rotationDegrees(i * 360.0F / n));
         Quads.box(pose.last(), c, -half, -0.06F, r - w, half, 0.06F, r + w);
         pose.popPose();
      }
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
