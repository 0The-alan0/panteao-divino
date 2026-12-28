package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pantheon.entity.ServantEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

public class ServantEntityRenderer extends HumanoidMobRenderer<ServantEntity, HumanoidModel<ServantEntity>> {
   public ServantEntityRenderer(Context ctx) {
      super(ctx, new HumanoidModel(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
      this.addLayer(
         new HumanoidArmorLayer(
            this,
            new HumanoidModel(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
            new HumanoidModel(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
            ctx.getModelManager()
         )
      );
   }

   public ResourceLocation getTextureLocation(ServantEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("pantheon", "textures/entity/servant_" + entity.getGod().id + ".png");
   }

   protected void scale(ServantEntity entity, PoseStack matrices, float amount) {
      if (entity.isBoss()) {
         matrices.scale(1.28F, 1.28F, 1.28F);
      }
   }
}
