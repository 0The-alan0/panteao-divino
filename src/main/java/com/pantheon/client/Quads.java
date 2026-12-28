package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

final class Quads {
   static void v(PoseStack.Pose p, VertexConsumer c, float x, float y, float z, float u, float t, int rgb, int a) {
      c.addVertex(p, x, y, z).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, a).setUv(u, t)
         .setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(p, 0.0F, 1.0F, 0.0F);
   }

   static void flat(PoseStack.Pose p, VertexConsumer c, float r, float y, int rgb, int a) {
      v(p, c, -r, y, -r, 0, 0, rgb, a);
      v(p, c, -r, y, r, 0, 1, rgb, a);
      v(p, c, r, y, r, 1, 1, rgb, a);
      v(p, c, r, y, -r, 1, 0, rgb, a);
   }

   static void cylinder(PoseStack.Pose p, VertexConsumer c, float r, float y0, float y1, float scroll, int[] colors, int a) {
      int n = 28;
      for (int i = 0; i < n; i++) {
         double a0 = Math.PI * 2 * i / n, a1 = Math.PI * 2 * (i + 1) / n;
         float x0 = (float) Math.cos(a0) * r, z0 = (float) Math.sin(a0) * r;
         float x1 = (float) Math.cos(a1) * r, z1 = (float) Math.sin(a1) * r;
         int rgb = colors[i * colors.length / n];
         float u0 = i / (float) n * 3, u1 = (i + 1) / (float) n * 3, len = (y1 - y0) / 8;
         v(p, c, x0, y0, z0, u0, scroll, rgb, a);
         v(p, c, x1, y0, z1, u1, scroll, rgb, a);
         v(p, c, x1, y1, z1, u1, scroll + len, rgb, a);
         v(p, c, x0, y1, z0, u0, scroll + len, rgb, a);
      }
   }

   static void sphere(PoseStack.Pose p, VertexConsumer c, float r, int rgb, int a) {
      int n = 16, m = 10;
      for (int i = 0; i < n; i++) {
         for (int j = 0; j < m; j++) {
            int[][] q = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
            for (int[] k : q) {
               double lon = Math.PI * 2 * k[0] / n, lat = Math.PI * k[1] / m;
               v(p, c, (float) (Math.sin(lat) * Math.cos(lon)) * r, (float) Math.cos(lat) * r, (float) (Math.sin(lat) * Math.sin(lon)) * r,
                  k[0] / (float) n, k[1] / (float) m, rgb, a);
            }
         }
      }
   }

   // caixa so com posicoes, para o efeito do portal do End
   static void box(PoseStack.Pose p, VertexConsumer c, float x0, float y0, float z0, float x1, float y1, float z1) {
      float[][] f = {
         {x0,y0,z0, x0,y1,z0, x1,y1,z0, x1,y0,z0}, {x0,y0,z1, x1,y0,z1, x1,y1,z1, x0,y1,z1},
         {x0,y0,z0, x0,y0,z1, x0,y1,z1, x0,y1,z0}, {x1,y0,z0, x1,y1,z0, x1,y1,z1, x1,y0,z1},
         {x0,y0,z0, x1,y0,z0, x1,y0,z1, x0,y0,z1}, {x0,y1,z0, x0,y1,z1, x1,y1,z1, x1,y1,z0}};
      for (float[] q : f) {
         for (int i = 0; i < 12; i += 3) {
            c.addVertex(p, q[i], q[i + 1], q[i + 2]);
         }
      }
   }
}
