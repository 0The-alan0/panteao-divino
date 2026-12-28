package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pantheon.entity.EffectEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class EffectRenderer extends EntityRenderer<EffectEntity> {
   private static final ResourceLocation BEAM = tex("beam"), MARK = tex("mark"), RING = tex("ring");
   private static final int[] RAINBOW = {0xFF2030, 0xFF8C00, 0xFFE600, 0x30E050, 0x20C8FF, 0x2850FF, 0xA040FF};

   private static ResourceLocation tex(String n) {
      return ResourceLocation.fromNamespaceAndPath("pantheon", "textures/fx/" + n + ".png");
   }

   public EffectRenderer(EntityRendererProvider.Context ctx) {
      super(ctx);
   }

   @Override
   public boolean shouldRender(EffectEntity e, Frustum frustum, double x, double y, double z) {
      return true;
   }

   @Override
   public void render(EffectEntity e, float yaw, float delta, PoseStack pose, MultiBufferSource buffers, int light) {
      float age = e.tickCount + delta;
      float t = Math.min(1.0F, age / Math.max(1, e.life()));
      int[] colors = e.color() == 0 ? RAINBOW : new int[]{e.color(), 0xFFFFFF, e.color()};
      int main = e.color() == 0 ? 0xFFE6A0 : e.color();
      float fade = Math.min(1.0F, (1.0F - t) * 4.0F);
      pose.pushPose();
      if (e.kind() == EffectEntity.BEAM) {
         float grow = Math.min(1.0F, age / 10.0F);
         float bottom = 90.0F * (1.0F - grow);
         float r = e.size() * (0.4F + 0.6F * fade);
         Quads.cylinder(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(BEAM)), r, bottom, 120.0F, -age * 0.12F, colors, (int) (210 * fade));
         pose.mulPose(Axis.YP.rotationDegrees(age * 9.0F));
         Quads.cylinder(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(BEAM)), r * 1.35F, bottom, 120.0F, -age * 0.07F, colors, (int) (90 * fade));
         Quads.cylinder(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(BEAM)), r * 0.45F, bottom, 120.0F, -age * 0.2F, new int[]{0xFFFFFF}, (int) (180 * fade));
      } else if (e.kind() == EffectEntity.MARK) {
         float r = e.size() * Math.min(1.0F, age / 8.0F);
         Quads.flat(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(MARK)), r, 0.06F, main, (int) (255 * fade));
         pose.mulPose(Axis.YP.rotationDegrees(age * 2.0F));
         Quads.flat(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(RING)), r * 1.25F, 0.04F, main, (int) (180 * fade));
      } else if (e.kind() == EffectEntity.WAVE) {
         float r = 1.0F + e.size() * (float) Math.sqrt(t);
         int a = (int) (255 * (1.0F - t));
         Quads.flat(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(RING)), r, 0.1F, main, a);
         Quads.flat(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(RING)), r * 0.65F, 0.8F, 0xFFFFFF, a / 2);
         Quads.cylinder(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(BEAM)), 1.4F * (1.0F - t) + 0.1F, 0.0F, 14.0F, -age * 0.2F, colors, a);
         pose.translate(0.0F, 1.0F, 0.0F);
         Quads.sphere(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(BEAM)), r * 0.4F, main, a / 3);
      } else if (e.kind() == EffectEntity.PORTAL) {
         float r = e.size() * Math.min(1.0F, age / 10.0F) * Math.max(0.05F, fade);
         var dark = buffers.getBuffer(RenderType.endPortal());
         for (int i = 0; i < 24; i++) {
            double a0 = Math.PI * 2 * i / 24, a1 = Math.PI * 2 * (i + 1) / 24;
            var p = pose.last().pose();
            float x0 = (float) Math.cos(a0) * r, z0 = (float) Math.sin(a0) * r, x1 = (float) Math.cos(a1) * r, z1 = (float) Math.sin(a1) * r;
            dark.addVertex(p, 0, 0.09F, 0);
            dark.addVertex(p, x1, 0.09F, z1);
            dark.addVertex(p, x0, 0.09F, z0);
            dark.addVertex(p, 0, 0.09F, 0);
         }
         Quads.flat(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(RING)), r * 1.18F, 0.11F, main, 255);
         pose.mulPose(Axis.YP.rotationDegrees(age * 11.0F));
         Quads.cylinder(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(BEAM)), r, 0.0F, 1.6F, -age * 0.3F, colors, (int) (200 * fade));
         Quads.cylinder(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(BEAM)), r * 0.7F, 0.0F, 2.6F, -age * 0.45F, new int[]{main, 0xFFD040}, (int) (120 * fade));
      } else {
         pose.translate(0.0F, 2.0F, 0.0F);
         float r = 1.0F + e.size() * t;
         pose.mulPose(Axis.YP.rotationDegrees(age * 6.0F));
         if (t < 0.75F) {
            Quads.box(pose.last(), buffers.getBuffer(RenderType.endPortal()), -1.5F * (1 - t), 2.0F, -1.5F * (1 - t), 1.5F * (1 - t), 5.0F, 1.5F * (1 - t));
         }
         Quads.sphere(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(BEAM)), r, 0x8040FF, (int) (160 * (1 - t)));
         for (int i = 0; i < 3; i++) {
            pose.mulPose(Axis.XP.rotationDegrees(60.0F));
            Quads.flat(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(RING)), r * 1.2F, 0.0F, i == 1 ? 0xFFFFFF : 0x60C0FF, (int) (255 * (1 - t)));
         }
      }
      pose.popPose();
   }

   @Override
   public ResourceLocation getTextureLocation(EffectEntity e) {
      return BEAM;
   }
}
