package com.pantheon.world;

import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.ModEntities;
import com.pantheon.entity.ServantEntity;
import com.pantheon.entity.ServantOrder;
import com.pantheon.god.GodDomain;
import com.pantheon.god.GodType;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class AsgardRealm {
   public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("pantheon", "asgard"));
   public static final int Y = 100;
   private static final int R = 50;
   private static final String[] NAMES = {"Astrid", "Bjorn", "Freya", "Leif", "Sigrid", "Ivar", "Helga", "Ragnar", "Ingrid", "Sven", "Liv", "Erik"};

   private static void set(ServerLevel w, int x, int y, int z, Block b) {
      w.setBlock(new BlockPos(x, y, z), b.defaultBlockState(), 2);
   }

   // Constroi a ilha uma unica vez.
   public static ServerLevel ensure(MinecraftServer server) {
      ServerLevel w = server.getLevel(KEY);
      if (w == null) {
         return null;
      }
      PantheonSavedData data = PantheonSavedData.get(server);
      if (data.asgardBuilt) {
         return w;
      }
      for (int cx = -4; cx <= 3; cx++) {
         for (int cz = -4; cz <= 3; cz++) {
            w.getChunk(cx, cz);
         }
      }
      Random rnd = new Random(9);
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            double d = Math.sqrt(x * x + z * z);
            if (d > R) {
               continue;
            }
            int depth = 3 + (int) ((1.0 - d / R) * 30) + rnd.nextInt(3);
            set(w, x, Y, z, Blocks.GRASS_BLOCK);
            for (int y = 1; y <= depth; y++) {
               set(w, x, Y - y, z, y < 3 ? Blocks.DIRT : rnd.nextInt(14) == 0 ? Blocks.GOLD_ORE : Blocks.STONE);
            }
            if (d > R - 1.5) {
               set(w, x, Y + 1, z, Blocks.QUARTZ_SLAB);
            }
         }
      }
      // ponte arco-iris da chegada ate o castelo
      Block[] rainbow = {Blocks.RED_STAINED_GLASS, Blocks.ORANGE_STAINED_GLASS, Blocks.YELLOW_STAINED_GLASS, Blocks.LIME_STAINED_GLASS,
         Blocks.LIGHT_BLUE_STAINED_GLASS, Blocks.BLUE_STAINED_GLASS, Blocks.PURPLE_STAINED_GLASS};
      for (int z = 0; z <= 44; z++) {
         for (int x = -3; x <= 3; x++) {
            set(w, x, Y - 1, z, Blocks.SEA_LANTERN);
            set(w, x, Y, z, rainbow[x + 3]);
         }
      }
      for (StructureBuilder.BlockPlacement bp : StructureBuilder.generateCastle(new BlockPos(0, Y, -16), GodDomain.ASGARD, Direction.SOUTH)) {
         w.setBlock(bp.pos(), bp.state(), 2);
      }
      int[][] houses = {{-28, 8}, {28, 8}, {-30, -12}, {30, -12}, {-18, 26}, {18, 26}, {-32, 24}, {32, 24}};
      for (int[] h : houses) {
         house(w, h[0], h[1]);
      }
      for (int i = 0; i < 24; i++) {
         int[] h = houses[i % houses.length];
         Villager v = EntityType.VILLAGER.create(w);
         if (v != null) {
            v.moveTo(h[0] + (i % 3) - 1 + 0.5, Y + 1, h[1] + 6 + i / 8 + 0.5, rnd.nextInt(360), 0.0F);
            v.setCustomName(Component.literal(NAMES[i % NAMES.length] + " de Asgard"));
            v.setPersistenceRequired();
            w.addFreshEntity(v);
         }
      }
      for (int i = 0; i < 8; i++) {
         ServantEntity guard = ModEntities.SERVANT.create(w);
         if (guard != null) {
            BlockPos at = new BlockPos(i % 2 == 0 ? -5 : 5, Y + 1, 2 + (i / 2) * 10);
            guard.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, i % 2 == 0 ? -90.0F : 90.0F, 0.0F);
            guard.configure(i % 2 == 0 ? GodType.ODIN : GodType.THOR, null, false, false);
            guard.setOrder(ServantOrder.GUARD, at);
            guard.setCustomName(Component.literal("Guarda de Asgard"));
            w.addFreshEntity(guard);
         }
      }
      data.asgardBuilt = true;
      data.setDirty();
      return w;
   }

   private static void house(ServerLevel w, int cx, int cz) {
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            set(w, cx + x, Y, cz + z, Blocks.SPRUCE_PLANKS);
            boolean wall = Math.abs(x) == 3 || Math.abs(z) == 3;
            for (int y = 1; y <= 4; y++) {
               boolean door = z == 3 && x == 0 && y <= 2;
               boolean window = y == 2 && (x == 0 || z == 0);
               if (wall && !door) {
                  set(w, cx + x, Y + y, cz + z, Math.abs(x) == 3 && Math.abs(z) == 3 ? Blocks.STRIPPED_DARK_OAK_LOG
                     : window ? Blocks.YELLOW_STAINED_GLASS : Blocks.STRIPPED_SPRUCE_WOOD);
               }
            }
         }
      }
      for (int h = 0; h <= 4; h++) {
         for (int x = -4 + h; x <= 4 - h; x++) {
            for (int z = -4; z <= 4; z++) {
               if (Math.abs(x) == 4 - h) {
                  set(w, cx + x, Y + 5 + h, cz + z, h == 4 ? Blocks.GOLD_BLOCK : Blocks.DARK_OAK_PLANKS);
               } else if (Math.abs(z) == 3) {
                  set(w, cx + x, Y + 5 + h, cz + z, Blocks.STRIPPED_SPRUCE_WOOD);
               }
            }
         }
      }
      set(w, cx, Y + 1, cz, Blocks.SOUL_LANTERN);
      set(w, cx + 4, Y + 1, cz + 4, Blocks.DARK_OAK_FENCE);
      set(w, cx + 4, Y + 2, cz + 4, Blocks.SOUL_LANTERN);
   }
}
