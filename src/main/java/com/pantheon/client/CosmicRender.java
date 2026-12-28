package com.pantheon.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pantheon.item.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

// Espada da Eternidade com o efeito do portal do End.
final class CosmicRender {
   static void register() {
      BuiltinItemRendererRegistry.INSTANCE.register(ModItems.ETERNITY_WEAPON, (stack, mode, pose, buffers, light, overlay) -> {
         VertexConsumer c = buffers.getBuffer(RenderType.endPortal());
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
