package com.pantheon.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.level.block.Blocks;

// Quadro com o retrato do Eternity.
public final class EternityPainting {
   // moldura acima do trono, para o encosto nao tampar o quadro
   public static void hangAboveThrone(ServerLevel w, BlockPos castle) {
      for (int x = -2; x <= 2; x++) {
         for (int y = 7; y <= 10; y++) {
            boolean corner = Math.abs(x) == 2 && (y == 7 || y == 10);
            w.setBlockAndUpdate(castle.offset(x, y, -7), (corner ? Blocks.SEA_LANTERN : Blocks.CRYING_OBSIDIAN).defaultBlockState());
         }
      }
      hang(w, castle.offset(0, 8, -6), "eternity_castle");
   }

   public static void hang(ServerLevel w, BlockPos at, String variant) {
      var key = ResourceKey.create(Registries.PAINTING_VARIANT, ResourceLocation.fromNamespaceAndPath("pantheon", variant));
      w.registryAccess().registryOrThrow(Registries.PAINTING_VARIANT).getHolder(key)
         .ifPresent(v -> w.addFreshEntity(new Painting(w, at, Direction.SOUTH, v)));
   }
}

