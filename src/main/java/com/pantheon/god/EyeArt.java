package com.pantheon.god;

// Olho desenhado em 8x6: cada letra e uma cor da paleta, ponto e transparente.
public final class EyeArt {
   public static final int W = 8, H = 6;
   public static final int[] PALETTE = {0xFFFFFF, 0xC9D6FF, 0x40E0FF, 0x2858E8, 0x7A2CE0, 0xE860E8, 0xFFD040, 0xE02838, 0x08060F};
   public static final String[] PRESETS = {
      "..1111...100001.10066001100660 01.100001...1111..".replace(" ", ""),   // estrela
      "..4444...455554.45200254452002 54.455554...4444..".replace(" ", ""),   // galaxia
      "..3333...322223.32088023320880 23.322223...3333..".replace(" ", "")    // safira
   };

   public static String of(GodType god, String art) {
      return valid(art) ? art : PRESETS[god == GodType.GALACTON ? 2 : 0];
   }

   public static boolean valid(String art) {
      return art != null && art.matches("[0-8.]{48}");
   }
}
