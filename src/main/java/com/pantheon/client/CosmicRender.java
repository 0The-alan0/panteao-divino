package com.pantheon.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pantheon.item.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

// Espada da Eternidade com o efeito do portal do End.
final class CosmicRender {
   private static net.minecraft.client.model.TridentModel trident;

   static void register() {
      // Amrita: fruta feita do mesmo vazio da Eternidade
      BuiltinItemRendererRegistry.INSTANCE.register(ModItems.AMBROSIA, (stack, mode, pose, buffers, light, overlay) -> {
         VertexConsumer c = buffers.getBuffer(RenderType.endPortal());
         pose.pushPose();
         pose.translate(0.5F, 0.45F, 0.5F);
         float[] half = {0.12F, 0.22F, 0.28F, 0.3F, 0.28F, 0.22F, 0.12F};
         for (int i = 0; i < half.length; i++) {
            float y = -0.31F + i * 0.088F, r = half[i];
            Quads.box(pose.last(), c, -r, y, -r * 0.6F, r, y + 0.089F, r * 0.6F);
         }
         Quads.box(pose.last(), c, -0.025F, 0.3F, -0.025F, 0.025F, 0.42F, 0.025F);
         Quads.box(pose.last(), c, 0.02F, 0.36F, -0.02F, 0.2F, 0.43F, 0.02F);
         pose.popPose();
      });
      BuiltinItemRendererRegistry.INSTANCE.register(ModItems.ETERNITY_WEAPON, (stack, mode, pose, buffers, light, overlay) -> {
         VertexConsumer c = buffers.getBuffer(RenderType.endPortal());
         var bow = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
         if (bow != null && bow.value() == 2) {   // tridente vanilla com o efeito do Vazio
            if (trident == null) {
               trident = new net.minecraft.client.model.TridentModel(net.minecraft.client.Minecraft.getInstance()
                  .getEntityModels().bakeLayer(net.minecraft.client.model.geom.ModelLayers.TRIDENT));
            }
            pose.pushPose();
            pose.scale(1.0F, -1.0F, -1.0F);
            trident.renderToBuffer(pose, c, light, overlay);
            pose.popPose();
            return;
         }
         if (bow != null && bow.value() == 1) {   // arco e flecha vanilla, so com o efeito do Vazio
            var player = net.minecraft.client.Minecraft.getInstance().player;
            int ticks = player != null && player.getUseItem() == stack ? player.getTicksUsingItem() : 20;
            int stage = ticks >= 18 ? 2 : ticks >= 13 ? 1 : 0;
            for (int[] px : VanillaShape.pixels("textures/item/bow_pulling_" + stage + ".png", 16, 0, 16)) {
               float x = px[0] / 16F, y = (15 - px[1]) / 16F;
               Quads.box(pose.last(), c, x, y, 7.5F / 16F, x + 1 / 16F, y + 1 / 16F, 8.5F / 16F);
            }
            return;
         }
         pose.pushPose();
         pose.translate(0.5F, 0.5F, 0.5F);
         Quads.box(pose.last(), c, -0.09F, -0.15F, -0.035F, 0.09F, 0.95F, 0.035F);
         Quads.box(pose.last(), c, -0.055F, 0.95F, -0.025F, 0.055F, 1.1F, 0.025F);
         Quads.box(pose.last(), c, -0.3F, -0.22F, -0.07F, 0.3F, -0.13F, 0.07F);
         Quads.box(pose.last(), c, -0.045F, -0.55F, -0.045F, 0.045F, -0.22F, 0.045F);
         Quads.box(pose.last(), c, -0.09F, -0.67F, -0.09F, 0.09F, -0.55F, 0.09F);
         pose.popPose();
      });
   }
}
