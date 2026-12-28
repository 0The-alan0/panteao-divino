package com.pantheon.client;

import com.pantheon.entity.CitizenEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CitizenRenderer extends HumanoidMobRenderer<CitizenEntity, HumanoidModel<CitizenEntity>> {
   public CitizenRenderer(EntityRendererProvider.Context ctx) {
      super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
   }

   @Override
   public ResourceLocation getTextureLocation(CitizenEntity e) {
      return ResourceLocation.fromNamespaceAndPath("pantheon", "textures/entity/citizen_" + e.godId() + "_" + e.look() + ".png");
   }
}
