package com.pantheon.god;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public enum GodDomain {
   DESERT(
      "desert",
      "Deserto",
      -2514890,
      -10732014,
      Blocks.SMOOTH_SANDSTONE,
      Blocks.CHISELED_SANDSTONE,
      Blocks.GOLD_BLOCK,
      Blocks.LAPIS_BLOCK,
      Blocks.SOUL_LANTERN,
      Blocks.SMOOTH_SANDSTONE_STAIRS,
      Blocks.SMOOTH_SANDSTONE_SLAB,
      Blocks.ORANGE_CARPET,
      Blocks.CUT_SANDSTONE,
      Items.GOLDEN_SWORD,
      Items.SANDSTONE
   ),
   MOON(
      "moon",
      "Lua",
      -3614209,
      -14143406,
      Blocks.QUARTZ_BLOCK,
      Blocks.DEEPSLATE_BRICKS,
      Blocks.AMETHYST_BLOCK,
      Blocks.LIGHT_BLUE_CONCRETE,
      Blocks.SOUL_LANTERN,
      Blocks.QUARTZ_STAIRS,
      Blocks.QUARTZ_SLAB,
      Blocks.WHITE_CARPET,
      Blocks.POLISHED_DIORITE,
      Items.IRON_SWORD,
      Items.QUARTZ
   ),
   SUN(
      "sun",
      "Sol",
      -15821,
      -9753848,
      Blocks.RED_SANDSTONE,
      Blocks.SMOOTH_RED_SANDSTONE,
      Blocks.GOLD_BLOCK,
      Blocks.QUARTZ_PILLAR,
      Blocks.SOUL_LANTERN,
      Blocks.RED_SANDSTONE_STAIRS,
      Blocks.RED_SANDSTONE_SLAB,
      Blocks.YELLOW_CARPET,
      Blocks.CUT_RED_SANDSTONE,
      Items.GOLDEN_SWORD,
      Items.GOLD_NUGGET
   ),
   OCEAN(
      "ocean",
      "Oceano",
      -13052728,
      -15975601,
      Blocks.PRISMARINE,
      Blocks.PRISMARINE_BRICKS,
      Blocks.DARK_PRISMARINE,
      Blocks.QUARTZ_BLOCK,
      Blocks.SOUL_LANTERN,
      Blocks.PRISMARINE_BRICK_STAIRS,
      Blocks.PRISMARINE_BRICK_SLAB,
      Blocks.CYAN_CARPET,
      Blocks.PRISMARINE_BRICKS,
      Items.TRIDENT,
      Items.PRISMARINE_SHARD
   ),
   SKY(
      "sky",
      "Céu e Trovão",
      -9721601,
      -14733471,
      Blocks.CALCITE,
      Blocks.QUARTZ_BLOCK,
      Blocks.GOLD_BLOCK,
      Blocks.LIGHT_BLUE_TERRACOTTA,
      Blocks.SOUL_LANTERN,
      Blocks.QUARTZ_STAIRS,
      Blocks.QUARTZ_SLAB,
      Blocks.LIGHT_BLUE_CARPET,
      Blocks.QUARTZ_PILLAR,
      Items.DIAMOND_AXE,
      Items.COPPER_INGOT
   ),
   UNDERWORLD(
      "underworld",
      "Submundo",
      -2078664,
      -13954794,
      Blocks.POLISHED_BLACKSTONE_BRICKS,
      Blocks.NETHER_BRICKS,
      Blocks.GOLD_BLOCK,
      Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS,
      Blocks.SOUL_LANTERN,
      Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,
      Blocks.POLISHED_BLACKSTONE_BRICK_SLAB,
      Blocks.RED_CARPET,
      Blocks.BASALT,
      Items.NETHERITE_SWORD,
      Items.NETHER_BRICK
   ),
   WINTER(
      "winter", "Inverno", -5574657, -14797232,
      Blocks.SNOW_BLOCK, Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.LIGHT_BLUE_CONCRETE, Blocks.SOUL_LANTERN,
      Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_SLAB, Blocks.LIGHT_BLUE_CARPET, Blocks.STRIPPED_SPRUCE_LOG,
      Items.IRON_SWORD, Items.SNOWBALL
   ),
   ASGARD(
      "asgard", "Asgard", -10496, -14145496,
      Blocks.STRIPPED_SPRUCE_WOOD, Blocks.DARK_OAK_PLANKS, Blocks.GOLD_BLOCK, Blocks.EMERALD_BLOCK, Blocks.SOUL_LANTERN, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.GREEN_CARPET, Blocks.STRIPPED_DARK_OAK_LOG,
      Items.IRON_SWORD, Items.IRON_NUGGET
   ),
   COSMIC(
      "cosmic", "Cosmos", -4149249, -15728604,
      Blocks.BLACK_CONCRETE, Blocks.CRYING_OBSIDIAN, Blocks.AMETHYST_BLOCK, Blocks.SEA_LANTERN, Blocks.SOUL_LANTERN, Blocks.PURPUR_STAIRS, Blocks.PURPUR_SLAB, Blocks.PURPLE_CARPET, Blocks.PURPUR_PILLAR,
      Items.NETHERITE_SWORD, Items.AMETHYST_SHARD
   ),
   VANILLA(
      "vanilla", "Vanilla", -10042267, -15389680,
      Blocks.STONE_BRICKS, Blocks.DIRT, Blocks.OAK_PLANKS, Blocks.MOSSY_STONE_BRICKS, Blocks.LANTERN, Blocks.OAK_STAIRS, Blocks.OAK_SLAB, Blocks.GREEN_CARPET, Blocks.OAK_LOG,
      Items.IRON_SWORD, Items.OAK_LOG
   );

   public final String id;
   public final String displayName;
   public final int accentColor;
   public final int bgColor;
   public final Block primaryBlock;
   public final Block secondaryBlock;
   public final Block trimBlock;
   public final Block detailBlock;
   public final Block lightBlock;
   public final Block stairBlock;
   public final Block slabBlock;
   public final Block carpetBlock;
   public final Block pillarBlock;
   public final Item servantWeapon;
   public final Item gatherItem;

   private GodDomain(
      String id,
      String displayName,
      int accentColor,
      int bgColor,
      Block primaryBlock,
      Block secondaryBlock,
      Block trimBlock,
      Block detailBlock,
      Block lightBlock,
      Block stairBlock,
      Block slabBlock,
      Block carpetBlock,
      Block pillarBlock,
      Item servantWeapon,
      Item gatherItem
   ) {
      this.id = id;
      this.displayName = displayName;
      this.accentColor = accentColor;
      this.bgColor = bgColor;
      this.primaryBlock = primaryBlock;
      this.secondaryBlock = secondaryBlock;
      this.trimBlock = trimBlock;
      this.detailBlock = detailBlock;
      this.lightBlock = lightBlock;
      this.stairBlock = stairBlock;
      this.slabBlock = slabBlock;
      this.carpetBlock = carpetBlock;
      this.pillarBlock = pillarBlock;
      this.servantWeapon = servantWeapon;
      this.gatherItem = gatherItem;
   }

   public net.minecraft.network.chat.MutableComponent title() {
      return net.minecraft.network.chat.Component.translatable("domain.pantheon." + this.id);
   }

   public ResourceLocation servantTexture() {
      return ResourceLocation.fromNamespaceAndPath("pantheon", "textures/entity/servant_" + this.id + ".png");
   }

   public ParticleOptions domainParticle() {
      return switch (this) {
         case DESERT -> ParticleTypes.SMOKE;
         case MOON -> ParticleTypes.END_ROD;
         case SUN -> ParticleTypes.FLAME;
         case OCEAN -> ParticleTypes.BUBBLE_POP;
         case SKY -> ParticleTypes.ELECTRIC_SPARK;
         case UNDERWORLD -> ParticleTypes.SOUL_FIRE_FLAME;
         case ASGARD -> ParticleTypes.HAPPY_VILLAGER;
         case COSMIC -> ParticleTypes.END_ROD;
         case WINTER -> ParticleTypes.SNOWFLAKE;
         case VANILLA -> ParticleTypes.HAPPY_VILLAGER;
      };
   }

   public boolean isAquatic() {
      return this == OCEAN;
   }

   public static GodDomain fromId(String id) {
      for (GodDomain d : values()) {
         if (d.id.equalsIgnoreCase(id)) {
            return d;
         }
      }

      return DESERT;
   }
}
