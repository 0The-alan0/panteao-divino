package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.pantheon.entity.SamsaraBossEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// Corpo proprio, sem nada de boneco: a Morte (caveira, manto, maos soltas, foice)
// e a Vida (coracao de luz, aneis, seis asas de folhas e cipos).
public class SamsaraBossRenderer extends EntityRenderer<SamsaraBossEntity> {
   private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath("pantheon", "textures/fx/white.png");
   private static final int BONE = 0xE8DFC8, CLOTH = 0x1A0E16, BLOOD = 0x8A1020, IRON = 0x50505C,
      LEAF = 0x3FA648, LEAF2 = 0x8EDC5A, GOLD = 0xF2C445, PETAL = 0xFF9CC8, BARK = 0x6A4A28;

   private MultiBufferSource buffers;
   private int light;

   public SamsaraBossRenderer(EntityRendererProvider.Context ctx) {
      super(ctx);
      this.shadowRadius = 2.0F;
   }

   @Override
   public ResourceLocation getTextureLocation(SamsaraBossEntity e) {
      return WHITE;
   }

   @Override
   public void render(SamsaraBossEntity e, float yaw, float delta, PoseStack pose, MultiBufferSource buffers, int light) {
      this.buffers = buffers;
      this.light = light;
      float age = e.tickCount + delta;
      int attack = e.attack();
      pose.pushPose();
      pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(delta, e.yBodyRotO, e.yBodyRot)));
      pose.translate(0.0F, 0.3F + Mth.sin(age * 0.08F) * 0.25F, 0.0F);
      if (attack == SamsaraBossEntity.TRANSFORM) {
         pose.mulPose(Axis.YP.rotationDegrees(age * 24.0F));
      }
      if (e.form() == 0) {
         death(pose, age, attack);
      } else {
         life(pose, age, attack);
      }
      pose.popPose();
      super.render(e, yaw, delta, pose, buffers, light);
   }

   private void death(PoseStack pose, float age, int attack) {
      // manto em camadas rasgadas
      for (int i = 0; i < 6; i++) {
         float y = 0.4F + i * 0.55F, r = 0.45F + i * 0.17F, sway = Mth.sin(age * 0.1F + i * 0.8F) * (6 - i) * 0.05F;
         box(pose, sway - r, y, -r * 0.6F, sway + r, y + 0.6F, r * 0.6F, i % 2 == 0 ? CLOTH : 0x2A1420, false);
         for (int k = -2; k <= 2; k++) {
            box(pose, sway + k * r * 0.4F - 0.07F, y - 0.35F - (k & 1) * 0.2F, r * 0.55F, sway + k * r * 0.4F + 0.07F, y, r * 0.62F, CLOTH, false);
         }
      }
      // costelas e coracao negro
      for (int i = 0; i < 4; i++) {
         float y = 2.5F + i * 0.32F, r = 0.7F + i * 0.1F;
         box(pose, -r, y, 0.75F, -0.1F, y + 0.13F, 0.9F, BONE, false);
         box(pose, 0.1F, y, 0.75F, r, y + 0.13F, 0.9F, BONE, false);
      }
      box(pose, -0.08F, 2.3F, 0.72F, 0.08F, 3.9F, 0.88F, BONE, false);
      orb(pose, 0, 2.95F, 0.62F, 0.28F + Mth.sin(age * 0.3F) * 0.05F, 0xFF2040, true);
      // ombros e espinhos
      box(pose, -1.6F, 3.7F, -0.6F, 1.6F, 4.1F, 0.6F, CLOTH, false);
      for (int s = -1; s <= 1; s += 2) {
         for (int i = 0; i < 3; i++) {
            float x = s * (1.0F + i * 0.3F);
            box(pose, x - 0.09F, 4.1F, -0.09F, x + 0.09F, 4.7F + i * 0.25F, 0.09F, BONE, false);
         }
      }
      // caveira com capuz, chifres e olhos
      box(pose, -0.85F, 4.3F, -0.9F, 0.85F, 6.0F, -0.35F, CLOTH, false);
      box(pose, -0.85F, 5.75F, -0.35F, 0.85F, 6.0F, 0.6F, CLOTH, false);
      box(pose, -0.62F, 4.55F, -0.35F, 0.62F, 5.65F, 0.65F, BONE, false);
      box(pose, -0.4F, 4.2F, -0.1F, 0.4F, 4.45F, 0.62F, BONE, false);
      for (int s = -1; s <= 1; s += 2) {
         box(pose, s * 0.34F - 0.17F, 4.98F, 0.6F, s * 0.34F + 0.17F, 5.28F, 0.67F, 0x000000, false);
         orb(pose, s * 0.34F, 5.13F, 0.68F, 0.09F, 0xFF3020, true);
         for (int i = 0; i < 5; i++) {
            float x = s * (0.7F + i * 0.2F), y = 5.7F + i * i * 0.07F;
            box(pose, x - 0.14F + i * 0.02F, y, -0.14F, x + 0.14F - i * 0.02F, y + 0.35F, 0.14F, i > 2 ? BLOOD : BONE, false);
         }
      }
      for (int i = -2; i <= 2; i++) {
         box(pose, i * 0.15F - 0.04F, 4.45F, 0.6F, i * 0.15F + 0.04F, 4.6F, 0.66F, 0x201018, false);
      }
      // maos soltas com garras
      float cast = attack == SamsaraBossEntity.IDLE ? 0 : 1.1F;
      for (int s = -1; s <= 1; s += 2) {
         pose.pushPose();
         pose.translate(s * 2.4F, 2.6F + cast + Mth.sin(age * 0.13F + s) * 0.3F, 0.7F);
         box(pose, -0.35F, 0, -0.2F, 0.35F, 0.55F, 0.2F, BONE, false);
         for (int f = 0; f < 4; f++) {
            float x = -0.34F + f * 0.19F;
            box(pose, x, -0.55F, -0.06F, x + 0.11F, 0, 0.08F, BONE, false);
            box(pose, x, -0.8F, 0.06F, x + 0.11F, -0.55F, 0.22F, BLOOD, false);
         }
         pose.popPose();
      }
      // foice gigante
      pose.pushPose();
      pose.translate(2.5F, 3.0F + cast, 0.7F);
      pose.mulPose(attack == SamsaraBossEntity.SCYTHE ? Axis.YP.rotationDegrees(age * 40.0F) : Axis.ZP.rotationDegrees(-12.0F));
      box(pose, -0.09F, -2.6F, -0.09F, 0.09F, 3.4F, 0.09F, BARK, false);
      for (int i = 0; i < 9; i++) {
         float x = -i * 0.34F, y = 3.3F - i * i * 0.026F, w = 0.55F - i * 0.05F;
         box(pose, x - 0.36F, y - w, -0.05F, x, y, 0.05F, IRON, false);
         box(pose, x - 0.36F, y - w - 0.08F, -0.03F, x, y - w, 0.03F, 0xFF4050, true);
      }
      pose.popPose();
      // caveirinhas em orbita
      for (int i = 0; i < 5; i++) {
         float a = age * 0.05F + i * Mth.TWO_PI / 5;
         pose.pushPose();
         pose.translate(Mth.cos(a) * 3.4F, 4.0F + Mth.sin(age * 0.09F + i) * 0.8F, Mth.sin(a) * 3.4F);
         pose.mulPose(Axis.YP.rotationDegrees(-a * Mth.RAD_TO_DEG));
         box(pose, -0.22F, -0.2F, -0.22F, 0.22F, 0.24F, 0.22F, BONE, false);
         orb(pose, 0.23F, 0.04F, -0.09F, 0.05F, 0x40E0FF, true);
         orb(pose, 0.23F, 0.04F, 0.09F, 0.05F, 0x40E0FF, true);
         orb(pose, 0, -0.45F, 0, 0.14F, 0x40E0FF, true);
         pose.popPose();
      }
   }

   private void life(PoseStack pose, float age, int attack) {
      float pulse = 1.0F + Mth.sin(age * 0.2F) * 0.07F + (attack == SamsaraBossEntity.BLOOM ? 0.3F : 0);
      orb(pose, 0, 3.4F, 0, 0.75F * pulse, 0xFFF4B0, true);
      shell(pose, 0, 3.4F, 0, 1.05F * pulse, 0x80FF90, 90);
      // tres aneis girando como giroscopio
      for (int k = 0; k < 3; k++) {
         pose.pushPose();
         pose.translate(0, 3.4F, 0);
         pose.mulPose(Axis.YP.rotationDegrees(age * (2 + k) + k * 60));
         pose.mulPose(Axis.XP.rotationDegrees(k * 55 + age * (1.5F + k)));
         float r = 1.45F + k * 0.38F;
         for (int i = 0; i < 24; i++) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(i * 15));
            box(pose, -r * 0.135F, r - 0.06F, -0.07F, r * 0.135F, r + 0.06F, 0.07F, GOLD, false);
            pose.popPose();
         }
         pose.popPose();
      }
      // seis asas de folhas
      for (int s = -1; s <= 1; s += 2) {
         for (int w = 0; w < 3; w++) {
            pose.pushPose();
            pose.translate(s * 0.7F, 3.4F + (1 - w) * 0.55F, -0.5F);
            pose.mulPose(Axis.YP.rotationDegrees(s * (12 + Mth.sin(age * 0.12F + w) * 18)));
            pose.mulPose(Axis.ZP.rotationDegrees(s * (38 - w * 38)));
            for (int i = 0; i < 8; i++) {
               float x = s * (0.3F + i * 0.45F), h = 0.75F * Mth.sin((i + 1) / 9.0F * Mth.PI) + 0.12F;
               box(pose, x - 0.24F, -h * 0.7F, -0.03F - i * 0.004F, x + 0.24F, h * 0.45F, 0.03F, i % 2 == 0 ? LEAF : LEAF2, false);
               box(pose, x - 0.24F, -0.04F, 0.035F, x + 0.24F, 0.04F, 0.05F, GOLD, true);
            }
            pose.popPose();
         }
      }
      // coroa de flor
      for (int i = 0; i < 10; i++) {
         pose.pushPose();
         pose.translate(0, 5.3F, 0);
         pose.mulPose(Axis.YP.rotationDegrees(i * 36 + age * 0.8F));
         pose.mulPose(Axis.ZP.rotationDegrees(28 + Mth.sin(age * 0.07F) * 10));
         box(pose, 0.25F, -0.05F, -0.2F, 1.1F, 0.05F, 0.2F, i % 2 == 0 ? PETAL : 0xFFD6E8, false);
         box(pose, 1.1F, -0.04F, -0.12F, 1.4F, 0.04F, 0.12F, PETAL, false);
         pose.popPose();
      }
      orb(pose, 0, 5.45F, 0, 0.3F, GOLD, true);
      // cipos que balancam
      for (int v = 0; v < 6; v++) {
         float a = v * Mth.TWO_PI / 6;
         for (int i = 0; i < 9; i++) {
            float r = 0.35F + i * 0.12F + Mth.sin(age * 0.11F + v + i * 0.6F) * 0.15F;
            float x = Mth.cos(a) * r, z = Mth.sin(a) * r, y = 2.4F - i * 0.27F, w = 0.14F - i * 0.01F;
            box(pose, x - w, y - 0.15F, z - w, x + w, y + 0.15F, z + w, i % 3 == 2 ? LEAF2 : LEAF, false);
         }
         orb(pose, Mth.cos(a) * 1.45F, 0.05F, Mth.sin(a) * 1.45F, 0.12F, PETAL, true);
      }
   }

   private VertexConsumer buffer(boolean glow) {
      return this.buffers.getBuffer(glow ? RenderType.entityTranslucentEmissive(WHITE) : RenderType.entityCutoutNoCull(WHITE));
   }

   private void vertex(PoseStack.Pose p, VertexConsumer c, float x, float y, float z, int rgb, int a, boolean glow) {
      c.addVertex(p, x, y, z).setColor(a << 24 | rgb).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(glow ? 0xF000F0 : this.light).setNormal(p, 0.0F, 1.0F, 0.0F);
   }

   // caixa colorida, com cada face um pouco mais clara ou escura
   private void box(PoseStack pose, float x0, float y0, float z0, float x1, float y1, float z1, int rgb, boolean glow) {
      VertexConsumer c = buffer(glow);
      float[][] f = {
         {x0,y0,z0, x0,y1,z0, x1,y1,z0, x1,y0,z0}, {x0,y0,z1, x1,y0,z1, x1,y1,z1, x0,y1,z1},
         {x0,y0,z0, x0,y0,z1, x0,y1,z1, x0,y1,z0}, {x1,y0,z0, x1,y1,z0, x1,y1,z1, x1,y0,z1},
         {x0,y0,z0, x1,y0,z0, x1,y0,z1, x0,y0,z1}, {x0,y1,z0, x0,y1,z1, x1,y1,z1, x1,y1,z0}};
      float[] shade = {0.7F, 0.95F, 0.78F, 0.78F, 0.55F, 1.0F};
      for (int k = 0; k < 6; k++) {
         float s = glow ? 1.0F : shade[k];
         int col = (int) ((rgb >> 16 & 255) * s) << 16 | (int) ((rgb >> 8 & 255) * s) << 8 | (int) ((rgb & 255) * s);
         for (int i = 0; i < 12; i += 3) {
            vertex(pose.last(), c, f[k][i], f[k][i + 1], f[k][i + 2], col, 255, glow);
         }
      }
   }

   private void orb(PoseStack pose, float x, float y, float z, float r, int rgb, boolean glow) {
      pose.pushPose();
      pose.translate(x, y, z);
      Quads.sphere(pose.last(), buffer(glow), r, rgb, 255);
      pose.popPose();
   }

   private void shell(PoseStack pose, float x, float y, float z, float r, int rgb, int alpha) {
      pose.pushPose();
      pose.translate(x, y, z);
      Quads.sphere(pose.last(), buffer(true), r, rgb, alpha);
      pose.popPose();
   }
}
