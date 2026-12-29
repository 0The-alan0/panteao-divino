package com.pantheon.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pantheon.item.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

// Espada da Eternidade com o efeito do portal do End.
final class CosmicRender {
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
         pose.pushPose();
         pose.translate(0.5F, 0.5F, 0.5F);
         var bow = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
         if (bow != null && bow.value() == 1) {   // arco com flecha
            for (int i = -5; i <= 5; i++) {
               float y = i * 0.13F, z = -0.22F + i * i * 0.016F;
               Quads.box(pose.last(), c, -0.05F, y - 0.075F, z - 0.05F, 0.05F, y + 0.075F, z + 0.05F);
            }
            Quads.box(pose.last(), c, -0.008F, -0.66F, 0.18F, 0.008F, 0.66F, 0.196F);
            Quads.box(pose.last(), c, -0.025F, -0.025F, -0.55F, 0.025F, 0.025F, 0.3F);
            Quads.box(pose.last(), c, -0.08F, -0.015F, -0.66F, 0.08F, 0.015F, -0.5F);
            pose.popPose();
            return;
         }
         Quads.box(pose.last(), c, -0.09F, -0.15F, -0.035F, 0.09F, 0.95F, 0.035F);
         Quads.box(pose.last(), c, -0.055F, 0.95F, -0.025F, 0.055F, 1.1F, 0.025F);
         Quads.box(pose.last(), c, -0.3F, -0.22F, -0.07F, 0.3F, -0.13F, 0.07F);
         Quads.box(pose.last(), c, -0.045F, -0.55F, -0.045F, 0.045F, -0.22F, 0.045F);
         Quads.box(pose.last(), c, -0.09F, -0.67F, -0.09F, 0.09F, -0.55F, 0.09F);
         pose.popPose();
      });
   }
}
