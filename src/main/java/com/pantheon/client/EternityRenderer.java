package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pantheon.entity.EternityEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.core.BlockPos;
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
      }
   }

   @Override
   public ResourceLocation getTextureLocation(EternityEntity entity) {
      return TEXTURE;
   }

   @Override
   protected void scale(EternityEntity entity, PoseStack pose, float delta) {
      pose.scale(9.0F, 9.0F, 9.0F);
      pose.translate(0.0F, 0.62F, 0.0F);
   }

   @Override
   protected int getBlockLightLevel(EternityEntity entity, BlockPos pos) {
      return 15;
   }
}
