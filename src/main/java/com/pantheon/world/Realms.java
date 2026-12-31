package com.pantheon.world;

import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.ModEntities;
import com.pantheon.entity.ServantEntity;
import com.pantheon.entity.ServantOrder;
import com.pantheon.god.GodDomain;
import com.pantheon.god.GodType;
import com.pantheon.item.ModItems;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

// Cada area tem a sua propria dimensao.
public final class Realms {
   public static final int Y = 100;
   private static final int R = 50;

   public static String id(GodType g) {
      return g == GodType.THOR || g == GodType.ODIN || g == GodType.LOKI ? "asgard" : g.isCosmic() ? "cosmic" : g.id;
   }

   public static ResourceKey<Level> key(GodType g) {
      return ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("pantheon", "world_" + id(g)));
   }

   public static boolean isRealm(ResourceKey<Level> k) {
      return k.location().getNamespace().equals("pantheon") && (k.location().getPath().startsWith("realm_") || k.location().getPath().startsWith("world_"));
   }

   // altura do chao (o santuario cosmico e um oceano sem fim)
   public static int floor(GodType g) {
      return g.isCosmic() ? 3 : Y;
   }

   private static void set(ServerLevel w, int x, int y, int z, Block b) {
      w.setBlock(new BlockPos(x, y, z), b.defaultBlockState(), 2);
   }

   private static Block ground(GodType g) {
      return switch (g) {
         case ANUBIS -> Blocks.SMOOTH_SANDSTONE;
         case SETH -> Blocks.RED_SAND;
         case KHONSHU -> Blocks.END_STONE;
         case ARTEMIS -> Blocks.CALCITE;
         case RA -> Blocks.SAND;
         case APOLO -> Blocks.MOSS_BLOCK;
         case POSEIDON -> Blocks.PRISMARINE;
         case SOBEK -> Blocks.MUD;
         case ZEUS -> Blocks.CALCITE;
         case ATENA -> Blocks.SMOOTH_QUARTZ;
         case HERMES -> Blocks.WHITE_CONCRETE;
         case HADES -> Blocks.NETHERRACK;
         case HEFESTO -> Blocks.BASALT;
         case ARES -> Blocks.COARSE_DIRT;
         case SKADI -> Blocks.SNOW_BLOCK;
         case QUIONE -> Blocks.PACKED_ICE;
         case BOREAS -> Blocks.WHITE_CONCRETE_POWDER;
         case BLAZE -> Blocks.NETHERRACK;
         case ENDERMAN -> Blocks.END_STONE;
         default -> Blocks.GRASS_BLOCK;
      };
   }

   public static ServerLevel ensure(MinecraftServer server, GodType g) {
      ServerLevel w = server.getLevel(key(g));
      if (w == null) {
         return null;
      }
      PantheonSavedData data = PantheonSavedData.get(server);
      if (data.builtRealms.contains("w_" + id(g))) {
         return w;
      }
      for (int cx = -4; cx <= 3; cx++) {
         for (int cz = -4; cz <= 3; cz++) {
            w.getChunk(cx, cz);
         }
      }
      if (g.isCosmic()) {
         cosmos(w);
      } else {
         island(w, id(g).equals("asgard") ? GodType.ODIN : g);
      }
      data.builtRealms.add("w_" + id(g));
      data.setDirty();
      return w;
   }

   private static void column(ServerLevel w, int x, int z, int h, Block body, Block top) {
      for (int y = 1; y <= h; y++) {
         set(w, x, Y + y, z, body);
      }
      set(w, x, Y + h + 1, z, top);
   }

   // Enfeites que deixam cada reino diferente.
   private static void decorate(ServerLevel w, GodType g, Random rnd) {
      for (int i = 0; i < 70; i++) {
         double a = rnd.nextDouble() * Math.PI * 2;
         double r = 36 + rnd.nextDouble() * 11;
         int x = (int) (Math.cos(a) * r), z = (int) (Math.sin(a) * r);
         if (Math.abs(x) < 6 && z > 0) {
            continue;
         }
         switch (g) {
            case ANUBIS -> column(w, x, z, 3 + rnd.nextInt(4), Blocks.BLACKSTONE, Blocks.GOLD_BLOCK);
            case SETH -> column(w, x, z, 1 + rnd.nextInt(5), Blocks.RED_SANDSTONE, Blocks.RED_SANDSTONE_SLAB);
            case KHONSHU, ARTEMIS -> {
               int c = 2 + rnd.nextInt(3);
               for (int dx = -c; dx <= c; dx++) {
                  for (int dz = -c; dz <= c; dz++) {
                     if (dx * dx + dz * dz <= c * c) {
                        set(w, x + dx, Y, z + dz, Blocks.AIR);
                        set(w, x + dx, Y - 1, z + dz, Blocks.LIGHT_GRAY_CONCRETE);
                     }
                  }
               }
               if (g == GodType.ARTEMIS && i % 3 == 0) {
                  column(w, x, z, 4, Blocks.BIRCH_LOG, Blocks.SEA_LANTERN);
               }
            }
            case BLAZE -> column(w, x, z, 3 + rnd.nextInt(6), Blocks.NETHER_BRICKS, Blocks.GLOWSTONE);
            case ENDERMAN -> column(w, x, z, 4 + rnd.nextInt(8), Blocks.OBSIDIAN, Blocks.END_ROD);
            case RA -> column(w, x, z, 5 + rnd.nextInt(6), Blocks.CUT_SANDSTONE, Blocks.GLOWSTONE);
            case APOLO, THOR, ODIN, LOKI, GOLEM, STEVE, ALEX -> {
               column(w, x, z, 4, g == GodType.APOLO || g.isVanilla() ? Blocks.OAK_LOG : Blocks.SPRUCE_LOG, Blocks.SHROOMLIGHT);
               for (int dx = -2; dx <= 2; dx++) {
                  for (int dz = -2; dz <= 2; dz++) {
                     if (Math.abs(dx) + Math.abs(dz) < 4 && (dx != 0 || dz != 0)) {
                        set(w, x + dx, Y + 4, z + dz, g == GodType.APOLO ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
                     }
                  }
               }
            }
            case POSEIDON -> column(w, x, z, 2 + rnd.nextInt(5), rnd.nextBoolean() ? Blocks.TUBE_CORAL_BLOCK : Blocks.BRAIN_CORAL_BLOCK, Blocks.SEA_LANTERN);
            case SOBEK -> {
               set(w, x, Y, z, Blocks.WATER);
               column(w, x + 1, z, 1 + rnd.nextInt(5), Blocks.MANGROVE_LOG, Blocks.MOSS_BLOCK);
            }
            case ZEUS, ATENA, HERMES -> column(w, x, z, 4 + rnd.nextInt(5), Blocks.QUARTZ_PILLAR, g == GodType.ZEUS ? Blocks.GOLD_BLOCK : Blocks.CHISELED_QUARTZ_BLOCK);
            case HADES -> column(w, x, z, 2 + rnd.nextInt(8), Blocks.NETHER_BRICKS, rnd.nextBoolean() ? Blocks.SOUL_LANTERN : Blocks.GLOWSTONE);
            case HEFESTO -> column(w, x, z, 1 + rnd.nextInt(4), Blocks.POLISHED_BASALT, rnd.nextBoolean() ? Blocks.MAGMA_BLOCK : Blocks.ANVIL);
            case ARES -> column(w, x, z, 2 + rnd.nextInt(3), Blocks.DARK_OAK_FENCE, rnd.nextBoolean() ? Blocks.RED_WOOL : Blocks.SKELETON_SKULL);
            default -> column(w, x, z, 2 + rnd.nextInt(7), Blocks.PACKED_ICE, Blocks.BLUE_ICE);
         }
      }
   }

   private static void chest(ServerLevel w, BlockPos at, Item food, int stacks) {
      w.setBlock(at, Blocks.CHEST.defaultBlockState(), 2);
      if (w.getBlockEntity(at) instanceof ChestBlockEntity box) {
         for (int i = 0; i < stacks; i++) {
            box.setItem(i, new ItemStack(food, food.getDefaultMaxStackSize()));
         }
      }
   }

   private static void cosmos(ServerLevel w) {
      int y = 3;
      for (int ring = 0; ring < 4; ring++) {
         for (int x = -7 + ring; x <= 7 - ring; x++) {
            for (int z = -22 + ring; z <= -8 - ring; z++) {
               set(w, x, y + ring, z, ring == 3 ? Blocks.AMETHYST_BLOCK : Blocks.CRYING_OBSIDIAN);
            }
         }
      }
      for (int x = -1; x <= 1; x++) {
         set(w, x, y + 4, -16, Blocks.PURPUR_BLOCK);
         for (int h = 4; h <= 10; h++) {
            set(w, x, y + h, -17, h == 10 ? Blocks.SEA_LANTERN : Blocks.PURPUR_PILLAR);
         }
      }
      set(w, -2, y + 4, -16, Blocks.PURPUR_SLAB);
      set(w, 2, y + 4, -16, Blocks.PURPUR_SLAB);
      w.setBlock(new BlockPos(0, y + 4, -15), com.pantheon.block.ModBlocks.THRONE_SEAT.defaultBlockState(), 2);
      chest(w, new BlockPos(3, y + 4, -14), ModItems.AMBROSIA, 9);
      for (int x = -2; x <= 2; x++) {
         for (int h = 4; h <= 10; h++) {
            set(w, x, y + h, -17, h == 10 ? Blocks.SEA_LANTERN : Blocks.PURPUR_PILLAR);
         }
      }
      EternityPainting.hang(w, new BlockPos(0, y + 8, -16), "eternity");
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         int px = (int) Math.round(Math.cos(a) * 30), pz = (int) Math.round(Math.sin(a) * 30);
         for (int h = 0; h < 9; h++) {
            set(w, px, y + h, pz, Blocks.PURPUR_PILLAR);
         }
         set(w, px, y + 9, pz, Blocks.END_ROD);
      }
   }

   private static void island(ServerLevel w, GodType g) {
      GodDomain d = g.domain;
      Random rnd = new Random(g.ordinal() + 9);
      boolean moon = d == GodDomain.MOON;
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            double dist = Math.sqrt(x * x + z * z);
            if (dist > R) {
               continue;
            }
            int depth = moon ? 3 + (int) Math.sqrt(R * R - dist * dist) : 3 + (int) ((1.0 - dist / R) * 28) + rnd.nextInt(3);
            set(w, x, Y - depth - 1, z, d.secondaryBlock);
            for (int y = 1; y <= depth; y++) {
               set(w, x, Y - y, z, moon ? (rnd.nextInt(9) == 0 ? Blocks.LIGHT_GRAY_CONCRETE : ground(g)) : y < 3 ? d.secondaryBlock : d == GodDomain.UNDERWORLD ? Blocks.NETHERRACK : Blocks.STONE);
            }
            set(w, x, Y, z, ground(g));
            if (dist > R - 1.5) {
               set(w, x, Y + 1, z, d.slabBlock);
            }
         }
      }
      // lagos tematicos
      Block liquid = moon ? Blocks.LIGHT_GRAY_CONCRETE : d == GodDomain.UNDERWORLD ? Blocks.LAVA : d == GodDomain.WINTER ? Blocks.BLUE_ICE : Blocks.WATER;
      for (int[] c : new int[][]{{-22, -30}, {22, -30}, {-40, 6}, {40, 6}}) {
         for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
               if (x * x + z * z <= 22) {
                  set(w, c[0] + x, Y, c[1] + z, liquid);
               }
            }
         }
      }
      Block[] rainbow = {Blocks.RED_STAINED_GLASS, Blocks.ORANGE_STAINED_GLASS, Blocks.YELLOW_STAINED_GLASS, Blocks.LIME_STAINED_GLASS,
         Blocks.LIGHT_BLUE_STAINED_GLASS, Blocks.BLUE_STAINED_GLASS, Blocks.PURPLE_STAINED_GLASS};
      for (int z = 0; z <= 44; z++) {
         for (int x = -3; x <= 3; x++) {
            set(w, x, Y - 1, z, Blocks.SEA_LANTERN);
            set(w, x, Y, z, d == GodDomain.ASGARD ? rainbow[x + 3] : Math.abs(x) == 3 ? d.trimBlock : d.primaryBlock);
         }
      }
      for (StructureBuilder.BlockPlacement bp : StructureBuilder.generateCastle(new BlockPos(0, Y, -16), d, Direction.SOUTH)) {
         w.setBlock(bp.pos(), bp.state(), 2);
      }
      chest(w, new BlockPos(4, Y + 1, -18), ModItems.getFood(g), 3);
      decorate(w, g, rnd);
      int[][] houses = {{-28, 8}, {28, 8}, {-30, -12}, {30, -12}, {-18, 26}, {18, 26}, {-32, 24}, {32, 24}};
      for (int[] h : houses) {
         house(w, d, h[0], h[1]);
         // telhado com a marca do deus
         set(w, h[0], Y + 10, h[1], ground(g));
      }
      for (int i = 0; i < 16; i++) {
         int[] h = houses[i % houses.length];
         com.pantheon.entity.CitizenEntity v = ModEntities.CITIZEN.create(w);
         if (v != null) {
            v.moveTo(h[0] + (i % 3) - 1 + 0.5, Y + 1, h[1] + 6 + i / 8 + 0.5, rnd.nextInt(360), 0.0F);
            GodType of = id(g).equals("asgard") ? GodType.byDomain(GodDomain.ASGARD).get(i % 2) : g;
            v.dress(of, i % 3);
            v.setCustomName(Component.literal(id(g).equals("asgard") ? "Morador de Asgard" : "Morador do reino de " + g.displayName));
            w.addFreshEntity(v);
         }
      }
      GodType patron = g;
      for (int i = 0; i < 8; i++) {
         ServantEntity guard = ModEntities.SERVANT.create(w);
         if (guard != null) {
            BlockPos at = new BlockPos(i % 2 == 0 ? -5 : 5, Y + 1, 2 + (i / 2) * 10);
            guard.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, i % 2 == 0 ? -90.0F : 90.0F, 0.0F);
            guard.configure(patron, null, false, false);
            if (d == GodDomain.ASGARD) {
               guard.makeGuard();
            }
            guard.setOrder(ServantOrder.GUARD, at);
            guard.setCustomName(Component.literal("Guarda: " + d.displayName));
            w.addFreshEntity(guard);
         }
      }
   }

   private static void house(ServerLevel w, GodDomain d, int cx, int cz) {
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            set(w, cx + x, Y, cz + z, d.secondaryBlock);
            boolean wall = Math.abs(x) == 3 || Math.abs(z) == 3;
            for (int y = 1; y <= 4; y++) {
               boolean door = z == 3 && x == 0 && y <= 2;
               boolean window = y == 2 && (x == 0 || z == 0);
               if (wall && !door) {
                  set(w, cx + x, Y + y, cz + z, Math.abs(x) == 3 && Math.abs(z) == 3 ? d.pillarBlock : window ? Blocks.GLASS : d.primaryBlock);
               }
            }
         }
      }
      for (int h = 0; h <= 4; h++) {
         for (int x = -4 + h; x <= 4 - h; x++) {
            for (int z = -4; z <= 4; z++) {
               if (Math.abs(x) == 4 - h) {
                  set(w, cx + x, Y + 5 + h, cz + z, h == 4 ? d.trimBlock : d.secondaryBlock);
               } else if (Math.abs(z) == 3) {
                  set(w, cx + x, Y + 5 + h, cz + z, d.primaryBlock);
               }
            }
         }
      }
      set(w, cx, Y + 1, cz, Blocks.SOUL_LANTERN);
   }
}
