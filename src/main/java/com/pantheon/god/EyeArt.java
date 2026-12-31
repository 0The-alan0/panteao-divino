package com.pantheon.god;

// Olho como o de uma skin: 2x2 pixels do rosto (ou so 2, deixando a linha de cima vazia).
public final class EyeArt {
   public static final int W = 2, H = 2;
   public static final int[] PALETTE = {0xFFFFFF, 0xC9D6FF, 0x40E0FF, 0x2858E8, 0x7A2CE0, 0xE860E8, 0xFFD040, 0xE02838, 0x08060F};
   public static final String[] PRESETS = {
      "..00",   // 2 pixels brancos
      "..23",   // 2 pixels azuis (o padrao)
      "0404"    // 4 pixels, branco e roxo
   };

   public static String of(GodType god, String art) {
      if (god == GodType.STEVE) {
         return "..00";
      }
      if (god == GodType.ALEX) {
         return "..22";
      }
      return valid(art) ? art : PRESETS[god == GodType.GALACTON ? 1 : 0];
   }

   public static boolean valid(String art) {
      return art != null && art.matches("[0-8.]{4}");
   }
}
