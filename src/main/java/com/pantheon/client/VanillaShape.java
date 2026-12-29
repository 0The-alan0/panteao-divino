package com.pantheon.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

// Le os pixels de uma textura vanilla para desenhar o mesmo formato com o efeito do Vazio.
final class VanillaShape {
   private static final Map<String, List<int[]>> CACHE = new HashMap<>();

   static List<int[]> pixels(String path, int maxX, int minY, int maxY) {
      return CACHE.computeIfAbsent(path + maxX + ":" + minY, k -> {
         List<int[]> out = new ArrayList<>();
         var res = Minecraft.getInstance().getResourceManager().getResource(ResourceLocation.withDefaultNamespace(path));
         if (res.isPresent()) {
            try (InputStream in = res.get().open(); NativeImage img = NativeImage.read(in)) {
               int s = img.getWidth() / (path.contains("/item/") ? 16 : 32);
               for (int y = minY; y < maxY; y++) {
                  for (int x = 0; x < maxX; x++) {
                     if ((img.getPixelRGBA(x * s, y * s) >>> 24) > 20) {
                        out.add(new int[]{x, y});
                     }
                  }
               }
            } catch (java.io.IOException e) {
               return out;
            }
         }
         return out;
      });
   }
}
