package com.pantheon.block;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ModBlocks {
   public static final Block THRONE_SEAT = registerBlock(
      "throne_seat", new ThroneSeatBlock(Properties.ofFullCopy(Blocks.GOLD_BLOCK).strength(2.5F).noOcclusion())
   );

   private static Block registerBlock(String name, Block block) {
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("pantheon", name);
      Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new net.minecraft.world.item.Item.Properties()));
      return (Block)Registry.register(BuiltInRegistries.BLOCK, id, block);
   }

   public static void init() {
   }
}
