package com.pantheon.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;

// Quadro 5x5 com o retrato do Eternity.
public final class EternityPainting {
   private static final ResourceKey<PaintingVariant> KEY =
      ResourceKey.create(Registries.PAINTING_VARIANT, ResourceLocation.fromNamespaceAndPath("pantheon", "eternity"));

   public static void hang(ServerLevel w, BlockPos at) {
      w.registryAccess().registryOrThrow(Registries.PAINTING_VARIANT).getHolder(KEY)
         .ifPresent(v -> w.addFreshEntity(new Painting(w, at, Direction.SOUTH, v)));
   }
}
