package com.pantheon.entity;

import com.pantheon.god.GodDomain;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

// O que os servos trazem quando trabalham.
final class Loot {
   static ItemStack roll(GodDomain d, RandomSource r) {
      int chance = r.nextInt(100);
      if (chance < 2) {
         return new ItemStack(Items.DIAMOND);
      }
      if (chance < 8) {
         return new ItemStack(r.nextBoolean() ? Items.GOLD_INGOT : Items.EMERALD, 1 + r.nextInt(2));
      }
      Item[] pool = chance < 45
         ? new Item[]{Items.OAK_LOG, Items.SPRUCE_LOG, Items.GRASS_BLOCK, Items.DIRT, Items.COBBLESTONE, Items.COAL, Items.IRON_INGOT, Items.BREAD, Items.APPLE, Items.STRING}
         : switch (d) {
            case MOON -> new Item[]{Items.END_STONE, Items.CHORUS_FRUIT, Items.END_STONE_BRICKS, Items.ENDER_PEARL, Items.AMETHYST_SHARD, Items.PURPUR_BLOCK};
            case DESERT -> new Item[]{Items.SAND, Items.SANDSTONE, Items.CACTUS, Items.DEAD_BUSH, Items.GOLD_NUGGET, Items.BONE};
            case SUN -> new Item[]{Items.RED_SAND, Items.TERRACOTTA, Items.GOLDEN_CARROT, Items.GLOWSTONE_DUST, Items.BLAZE_POWDER, Items.MELON_SLICE};
            case OCEAN -> new Item[]{Items.COD, Items.SALMON, Items.PRISMARINE_SHARD, Items.PRISMARINE_CRYSTALS, Items.KELP, Items.INK_SAC};
            case SKY -> new Item[]{Items.FEATHER, Items.QUARTZ, Items.COPPER_INGOT, Items.PHANTOM_MEMBRANE, Items.COOKED_CHICKEN, Items.LIGHTNING_ROD};
            case WINTER -> new Item[]{Items.SNOWBALL, Items.ICE, Items.PACKED_ICE, Items.SWEET_BERRIES, Items.COOKED_SALMON, Items.RABBIT_HIDE};
            case UNDERWORLD -> new Item[]{Items.NETHERRACK, Items.NETHER_BRICK, Items.SOUL_SAND, Items.QUARTZ, Items.MAGMA_CREAM, Items.BLACKSTONE};
            case ASGARD -> new Item[]{Items.OAK_LOG, Items.COOKED_BEEF, Items.HONEY_BOTTLE, Items.IRON_NUGGET, Items.GOLDEN_APPLE, Items.LEATHER};
            case VANILLA -> new Item[]{Items.DIAMOND, Items.BLAZE_ROD, Items.ENDER_PEARL, Items.IRON_BLOCK, Items.GOLDEN_APPLE, Items.EMERALD};
            case COSMIC -> new Item[]{Items.END_STONE, Items.CHORUS_FRUIT, Items.AMETHYST_SHARD, Items.ENDER_PEARL, Items.GLOW_INK_SAC, Items.OBSIDIAN};
         };
      return new ItemStack(pool[r.nextInt(pool.length)], 1 + r.nextInt(4));
   }
}
