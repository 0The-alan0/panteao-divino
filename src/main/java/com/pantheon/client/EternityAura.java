package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pantheon.god.GodType;
import com.pantheon.item.ModItems;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;

// Quem e a Eternidade anda com a aureola e os planetas do ser do trono.
final class EternityAura extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
   EternityAura(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
      super(parent);
   }

   @Override
   public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float a, float b, float c, float d, float e, float f) {
      if (!p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.getArmorSet(GodType.ETERNITY)[0])) {
         return;
      }
      pose.pushPose();
      pose.scale(-1.0F, -1.0F, 1.0F);
      pose.translate(0.0F, -1.501F, 0.0F);
      pose.translate(0.0F, 2.2F, 0.0F);
      pose.scale(1 / 9F, 1 / 9F, 1 / 9F);
      pose.translate(0.0F, -12.5F, 0.0F);
      EternityRenderer.aura(pose, buffers, p.tickCount + c);
      pose.popPose();
   }
}
