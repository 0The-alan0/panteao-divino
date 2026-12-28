package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pantheon.entity.ThrownWeaponEntity;
import com.pantheon.god.GodType;
import com.pantheon.item.GodWeaponItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

public class ThrownWeaponRenderer extends EntityRenderer<ThrownWeaponEntity> {
   private final ItemRenderer items;

   public ThrownWeaponRenderer(EntityRendererProvider.Context ctx) {
      super(ctx);
      this.items = ctx.getItemRenderer();
   }

   @Override
   public void render(ThrownWeaponEntity entity, float yaw, float delta, PoseStack pose, MultiBufferSource buffers, int light) {
      pose.pushPose();
      Vec3 v = entity.getDeltaMovement();
      GodType god = entity.getItem().getItem() instanceof GodWeaponItem w ? w.god : GodType.THOR;
      pose.mulPose(Axis.YP.rotationDegrees((float) Math.toDegrees(Mth.atan2(v.x, v.z))));
      if (god == GodType.THOR || god == GodType.KHONSHU) {
         pose.mulPose(Axis.XP.rotationDegrees((entity.tickCount + delta) * 40.0F));
      } else {
         float pitch = (float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance()));
         pose.mulPose(Axis.XP.rotationDegrees(90.0F - pitch));
      }
      pose.scale(2.0F, 2.0F, 2.0F);
      this.items.renderStatic(entity.getItem(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, pose, buffers, entity.level(), entity.getId());
      pose.popPose();
      super.render(entity, yaw, delta, pose, buffers, light);
   }

   @Override
   public ResourceLocation getTextureLocation(ThrownWeaponEntity entity) {
      return InventoryMenu.BLOCK_ATLAS;
   }
}
