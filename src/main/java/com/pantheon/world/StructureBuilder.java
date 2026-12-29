package com.pantheon.world;

import net.minecraft.world.level.block.LanternBlock;
import com.pantheon.block.ModBlocks;
import com.pantheon.entity.ServantEntity;
import com.pantheon.entity.ServantOrder;
import com.pantheon.god.GodDomain;
import com.pantheon.god.GodType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class StructureBuilder {
   private static final List<StructureBuilder.BuildJob> ACTIVE_JOBS = new ArrayList<>();

   public static void tick(MinecraftServer server) {
      Iterator<StructureBuilder.BuildJob> it = ACTIVE_JOBS.iterator();

      while (it.hasNext()) {
         StructureBuilder.BuildJob job = it.next();

         int placed;
         for (placed = 0; placed < job.blocksPerTick && !job.queue.isEmpty(); placed++) {
            StructureBuilder.BlockPlacement bp = job.queue.poll();
            job.world.setBlock(bp.pos(), bp.state(), 3);
         }

         if (++job.soundTick >= 4 && placed > 0) {
            job.soundTick = 0;
            job.world.playSound(null, job.center, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.7F, 1.0F);
            job.world
               .sendParticles(
                  job.domain.domainParticle(),
                  (double)job.center.getX() + 0.5,
                  (double)job.center.getY() + 3.0,
                  (double)job.center.getZ() + 0.5,
                  8,
                  3.0,
                  2.0,
                  3.0,
                  0.03
               );
         }

         if (job.queue.isEmpty()) {
            it.remove();
            ServerPlayer owner = job.ownerUuid != null ? server.getPlayerList().getPlayer(job.ownerUuid) : null;
            if (owner != null) {
               owner.displayClientMessage(
                  Component.literal("✦ Construção concluída: " + job.label + "!").withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}),
                  false
               );
               job.world.playSound(null, job.center, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
            }

            if (job.onComplete != null) {
               job.onComplete.run();
            }
         }
      }
   }

   public static void startThroneBuild(ServerPlayer player, GodType god) {
      ServerLevel world = player.serverLevel();
      Direction facing = player.getDirection();
      BlockPos origin = player.blockPosition().relative(facing, 7);
      ensureBuilders(player, god, origin);
      List<StructureBuilder.BlockPlacement> blocks = generateGiantThrone(origin, god.domain, facing.getOpposite());
      player.displayClientMessage(
         Component.literal("✦ Seus servos começaram a construir um Trono Gigante de " + god.displayName + "!").withStyle(ChatFormatting.GOLD), false
      );
      ACTIVE_JOBS.add(
         new StructureBuilder.BuildJob(
            world,
            player.getUUID(),
            "Trono Gigante de " + god.displayName,
            origin,
            god.domain,
            blocks,
            16,
            () -> KingdomManager.setAllServantsOrder(player, ServantOrder.GUARD, origin)
         )
      );
   }

   public static void startCastleBuild(ServerPlayer player, GodType god) {
      ServerLevel world = player.serverLevel();
      Direction facing = player.getDirection();
      BlockPos origin = player.blockPosition().relative(facing, 13);
      ensureBuilders(player, god, origin);
      List<StructureBuilder.BlockPlacement> blocks = generateCastle(origin, god.domain, facing.getOpposite());
      player.displayClientMessage(
         Component.literal(
               "✦ Seus servos começaram a erguer o " + (god.domain.isAquatic() ? "Palácio Subaquático" : "Castelo Real") + " de " + god.displayName + "!"
            )
            .withStyle(ChatFormatting.GOLD),
         false
      );
      ACTIVE_JOBS.add(
         new StructureBuilder.BuildJob(
            world,
            player.getUUID(),
            (god.domain.isAquatic() ? "Palácio de " : "Castelo de ") + god.displayName,
            origin,
            god.domain,
            blocks,
            36,
            () -> {
               KingdomManager.setAllServantsOrder(player, ServantOrder.GUARD, origin);
               if (god == GodType.ETERNITY) {
                  EternityPainting.hangAboveThrone(world, origin);
               }
            }
         )
      );
   }

   public static void buildEnemyKingdomInstant(ServerLevel world, BlockPos center, GodDomain domain, boolean aquatic) {
      for (StructureBuilder.BlockPlacement bp : generateCastle(center, domain, Direction.SOUTH)) {
         world.setBlock(bp.pos(), bp.state(), 3);
      }

      if (aquatic) {
         int R = 11;

         for (int x = -R; x <= R; x++) {
            for (int z = -R; z <= R; z++) {
               for (int y = 0; y <= 6; y++) {
                  BlockPos p = center.offset(x, y, z);
                  if (world.getBlockState(p).isAir()) {
                     world.setBlock(p, Blocks.WATER.defaultBlockState(), 3);
                  }
               }
            }
         }
      }

      BlockPos flag = center.offset(0, 11, 11);
      world.setBlock(flag, Blocks.OAK_FENCE.defaultBlockState(), 3);
      world.setBlock(flag.above(), Blocks.OAK_FENCE.defaultBlockState(), 3);
      world.setBlock(flag.above(2), Blocks.RED_WOOL.defaultBlockState(), 3);
      world.setBlock(flag.above(2).east(), Blocks.RED_WOOL.defaultBlockState(), 3);
   }

   private static void ensureBuilders(ServerPlayer player, GodType god, BlockPos site) {
      ServerLevel world = player.serverLevel();
      AABB search = player.getBoundingBox().inflate(24.0);
      List<ServantEntity> mine = world.getEntitiesOfClass(ServantEntity.class, search, sx -> !sx.isEnemy() && player.getUUID().equals(sx.getOwnerUuid()));
      if (mine.isEmpty()) {
         KingdomManager.summonServants(player, god, 3);
         mine = world.getEntitiesOfClass(ServantEntity.class, search, sx -> !sx.isEnemy() && player.getUUID().equals(sx.getOwnerUuid()));
      }

      Direction side = player.getDirection().getClockWise();
      int n = 0;
      for (ServantEntity s : mine) {
         // dos dois lados de quem mandou, sem tapar a visao
         double d = (n % 2 == 0 ? 1 : -1) * (3.0 + n / 2);
         n++;
         s.teleportTo(player.getX() + side.getStepX() * d, player.getY(), player.getZ() + side.getStepZ() * d);
         s.setOrder(ServantOrder.WORK_BUILD, player.blockPosition());
      }
   }

   public static List<StructureBuilder.BlockPlacement> generateGiantThrone(BlockPos center, GodDomain d, Direction face) {
      List<StructureBuilder.BlockPlacement> list = new ArrayList<>();
      BlockState primary = d.primaryBlock.defaultBlockState();
      BlockState secondary = d.secondaryBlock.defaultBlockState();
      BlockState trim = d.trimBlock.defaultBlockState();
      BlockState detail = d.detailBlock.defaultBlockState();
      BlockState light = d.lightBlock.defaultBlockState();
      BlockState carpet = d.carpetBlock.defaultBlockState();
      BlockState pillar = d.pillarBlock.defaultBlockState();
      BlockState air = Blocks.AIR.defaultBlockState();
      BlockState stairUp = (BlockState)d.stairBlock.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);

      for (int y = 1; y <= 6; y++) {
         for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
               list.add(new StructureBuilder.BlockPlacement(center.offset(x, y, z), air));
            }
         }
      }

      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            boolean border = Math.abs(x) == 3 || Math.abs(z) == 3;
            list.add(new StructureBuilder.BlockPlacement(center.offset(x, 0, z), border ? trim : primary));
         }
      }

      list.add(new StructureBuilder.BlockPlacement(center.offset(0, 1, 3), carpet));

      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 1; z++) {
            list.add(new StructureBuilder.BlockPlacement(center.offset(x, 1, z), x == 0 && z == 1 ? carpet : secondary));
         }
      }

      for (int x = -1; x <= 1; x++) {
         list.add(new StructureBuilder.BlockPlacement(center.offset(x, 1, 2), stairUp));
      }

      int[] rearX = new int[]{-3, 3};

      for (int px : rearX) {
         for (int y = 1; y <= 4; y++) {
            list.add(new StructureBuilder.BlockPlacement(center.offset(px, y, -3), pillar));
         }

         list.add(new StructureBuilder.BlockPlacement(center.offset(px, 5, -3), light));
      }

      list.add(new StructureBuilder.BlockPlacement(center.offset(-1, 2, 0), trim));
      list.add(new StructureBuilder.BlockPlacement(center.offset(0, 2, 0), ModBlocks.THRONE_SEAT.defaultBlockState()));
      list.add(new StructureBuilder.BlockPlacement(center.offset(1, 2, 0), trim));
      list.add(new StructureBuilder.BlockPlacement(center.offset(-1, 3, 0), primary));
      list.add(new StructureBuilder.BlockPlacement(center.offset(1, 3, 0), primary));

      for (int y = 2; y <= 5; y++) {
         for (int x = -1; x <= 1; x++) {
            boolean edge = Math.abs(x) == 1 || y == 5;
            BlockState b = x == 0 && y == 4 ? Blocks.SEA_LANTERN.defaultBlockState() : (edge ? trim : detail);
            list.add(new StructureBuilder.BlockPlacement(center.offset(x, y, -1), b));
         }
      }

      list.add(new StructureBuilder.BlockPlacement(center.offset(-1, 6, -1), trim));
      list.add(new StructureBuilder.BlockPlacement(center.offset(0, 6, -1), trim));
      list.add(new StructureBuilder.BlockPlacement(center.offset(1, 6, -1), trim));
      return list;
   }

   private static void put(List<BlockPlacement> list, BlockPos c, int x, int y, int z, BlockState state) {
      list.add(new BlockPlacement(c.offset(x, y, z), state));
   }

   private static void hangingLantern(List<BlockPlacement> list, BlockPos c, int x, int top, int z, int chain) {
      for (int i = 0; i < chain; i++) {
         put(list, c, x, top - i, z, Blocks.CHAIN.defaultBlockState());
      }
      put(list, c, x, top - chain, z, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   public static List<BlockPlacement> generateCastle(BlockPos c, GodDomain d, Direction face) {
      List<BlockPlacement> list = new ArrayList<>();
      BlockState primary = d.primaryBlock.defaultBlockState();
      BlockState secondary = d.secondaryBlock.defaultBlockState();
      BlockState trim = d.trimBlock.defaultBlockState();
      BlockState pillar = d.pillarBlock.defaultBlockState();
      BlockState carpet = d.carpetBlock.defaultBlockState();
      BlockState lantern = Blocks.SOUL_LANTERN.defaultBlockState();
      BlockState air = Blocks.AIR.defaultBlockState();
      BlockState glass = (d == GodDomain.UNDERWORLD ? Blocks.RED_STAINED_GLASS : d == GodDomain.OCEAN ? Blocks.CYAN_STAINED_GLASS
         : d == GodDomain.ASGARD ? Blocks.LIME_STAINED_GLASS : d == GodDomain.COSMIC ? Blocks.PURPLE_STAINED_GLASS
         : d == GodDomain.MOON || d == GodDomain.SKY || d == GodDomain.WINTER ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.ORANGE_STAINED_GLASS).defaultBlockState();
      int R = 11;

      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            put(list, c, x, -1, z, secondary);
            put(list, c, x, 0, z, (x + z) % 2 == 0 ? primary : secondary);
            for (int y = 1; y <= 20; y++) {
               put(list, c, x, y, z, air);
            }
         }
      }
      // muralhas com pilares, janelas e ameias
      for (int i = -R; i <= R; i++) {
         for (int y = 1; y <= 9; y++) {
            BlockState b = y == 9 || y == 1 ? trim : Math.abs(i) % 5 == 0 ? pillar
               : y >= 4 && y <= 6 && Math.abs(i) % 5 >= 2 && Math.abs(i) % 5 <= 3 ? glass : primary;
            put(list, c, i, y, -R, b);
            put(list, c, -R, y, i, b);
            put(list, c, R, y, i, b);
            boolean gate = Math.abs(i) <= 2 && y <= 5 - (Math.abs(i) == 2 ? 1 : 0);
            put(list, c, i, y, R, gate ? air : Math.abs(i) == 3 && y < 8 ? trim : b);
         }
         if (i % 2 == 0) {
            put(list, c, i, 10, -R, primary);
            put(list, c, i, 10, R, primary);
            put(list, c, -R, 10, i, primary);
            put(list, c, R, 10, i, primary);
         }
      }
      // tapete da entrada ao trono e postes com lanternas
      for (int z = 3; z <= R; z++) {
         for (int x = -1; x <= 1; x++) {
            put(list, c, x, 1, z, carpet);
         }
      }
      for (int z = 3; z <= R - 3; z += 3) {
         for (int x : new int[]{-4, 4}) {
            put(list, c, x, 1, z, trim);
            put(list, c, x, 2, z, pillar);
            put(list, c, x, 3, z, lantern);
         }
      }
      hangingLantern(list, c, -3, 8, R + 1, 1);
      hangingLantern(list, c, 3, 8, R + 1, 1);
      put(list, c, -3, 9, R + 1, trim);
      put(list, c, 3, 9, R + 1, trim);
      // torres redondas com telhado em cone
      for (int sx : new int[]{-R, R}) {
         for (int sz : new int[]{-R, R}) {
            for (int dx = -3; dx <= 3; dx++) {
               for (int dz = -3; dz <= 3; dz++) {
                  double dist = Math.sqrt(dx * dx + dz * dz);
                  for (int y = 1; y <= 14; y++) {
                     if (dist > 2.2 && dist <= 3.3) {
                        boolean window = (dx == 0 || dz == 0) && (y == 7 || y == 11);
                        put(list, c, sx + dx, y, sz + dz, window ? glass : y == 14 || y == 9 ? trim : secondary);
                     }
                  }
                  for (int h = 0; h <= 4; h++) {
                     double r = 3.8 - h * 0.85;
                     if (dist <= r && dist > r - 1.3) {
                        put(list, c, sx + dx, 15 + h, sz + dz, h % 2 == 0 ? trim : primary);
                     }
                  }
               }
            }
            put(list, c, sx, 19, sz, pillar);
            put(list, c, sx, 20, sz, lantern);
         }
      }
      // salao do trono
      for (int x : new int[]{-6, 6}) {
         for (int z : new int[]{-8, -3, 2}) {
            for (int y = 1; y <= 10; y++) {
               put(list, c, x, y, z, y == 1 || y == 10 ? trim : pillar);
            }
         }
      }
      for (int x = -7; x <= 7; x++) {
         for (int z = -9; z <= 3; z++) {
            boolean rim = Math.abs(x) == 7 || z == -9 || z == 3;
            put(list, c, x, 11, z, rim ? trim : (x == 0 || z == -3) ? secondary : d.isAquatic() ? glass : primary);
         }
      }
      list.addAll(generateGiantThrone(c.offset(0, 0, -5), d, Direction.SOUTH));
      for (int x : new int[]{-4, 4}) {
         hangingLantern(list, c, x, 10, -5, 2);
         hangingLantern(list, c, x, 10, 0, 2);
      }
      crown(list, c, d, trim, glass);
      return list;
   }

   // Topo diferente para cada area.
   private static void crown(List<BlockPlacement> list, BlockPos c, GodDomain d, BlockState trim, BlockState glass) {
      for (int x = -6; x <= 6; x++) {
         for (int z = -9; z <= 3; z++) {
            int zz = z + 3;
            double dist = Math.sqrt(x * x + zz * zz);
            int h = switch (d) {
               case DESERT -> 6 - Math.max(Math.abs(x), Math.abs(zz));
               case OCEAN, COSMIC -> dist <= 6 ? (int) Math.round(Math.sqrt(36 - dist * dist)) : -1;
               case ASGARD -> Math.abs(zz) <= 6 ? 6 - Math.abs(x) : -1;
               default -> -1;
            };
            if (h >= 0) {
               put(list, c, x, 12 + h, z, d == GodDomain.OCEAN || d == GodDomain.COSMIC ? glass : h % 2 == 0 ? trim : d.primaryBlock.defaultBlockState());
            }
         }
      }
      if (d == GodDomain.MOON || d == GodDomain.SUN) {
         for (int x = -5; x <= 5; x++) {
            for (int y = -5; y <= 5; y++) {
               double dist = Math.sqrt(x * x + y * y);
               boolean shape = d == GodDomain.SUN ? dist <= 3.5 || (dist <= 5.5 && (x == 0 || y == 0 || Math.abs(x) == Math.abs(y)))
                  : dist <= 5 && Math.sqrt((x - 2) * (x - 2) + (y - 1) * (y - 1)) > 3.8;
               if (shape) {
                  put(list, c, x, 18 + y, -3, trim);
               }
            }
         }
         put(list, c, 0, 12, -3, trim);
      }
      if (d == GodDomain.SKY || d == GodDomain.UNDERWORLD || d == GodDomain.WINTER) {
         int[][] spikes = {{0, -3, 8}, {-5, -8, 5}, {5, -8, 5}, {-5, 2, 5}, {5, 2, 5}};
         for (int[] s : spikes) {
            for (int y = 0; y < s[2]; y++) {
               put(list, c, s[0], 12 + y, s[1], d.pillarBlock.defaultBlockState());
            }
            put(list, c, s[0], 12 + s[2], s[1], Blocks.SOUL_LANTERN.defaultBlockState());
         }
      }
   }

   public static List<StructureBuilder.BlockPlacement> generateEnemyFortress(BlockPos center, GodDomain d, boolean aquatic) {
      List<StructureBuilder.BlockPlacement> list = new ArrayList<>();
      BlockState primary = d.primaryBlock.defaultBlockState();
      BlockState secondary = d.secondaryBlock.defaultBlockState();
      BlockState trim = d.trimBlock.defaultBlockState();
      BlockState light = d.lightBlock.defaultBlockState();
      BlockState fill = aquatic ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
      int R = 7;
      if (aquatic) {
         for (int x = -R - 3; x <= R + 3; x++) {
            for (int z = -R - 3; z <= R + 3; z++) {
               list.add(new StructureBuilder.BlockPlacement(center.offset(x, -1, z), Blocks.SAND.defaultBlockState()));

               for (int y = 0; y <= 6; y++) {
                  list.add(new StructureBuilder.BlockPlacement(center.offset(x, y, z), Blocks.WATER.defaultBlockState()));
               }
            }
         }
      }

      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            list.add(new StructureBuilder.BlockPlacement(center.offset(x, -1, z), secondary));
            if (!aquatic) {
               for (int y = 0; y <= 7; y++) {
                  if (y == 0) {
                     list.add(new StructureBuilder.BlockPlacement(center.offset(x, y, z), primary));
                  } else {
                     list.add(new StructureBuilder.BlockPlacement(center.offset(x, y, z), fill));
                  }
               }
            } else {
               list.add(new StructureBuilder.BlockPlacement(center.offset(x, 0, z), primary));
            }
         }
      }

      for (int i = -R; i <= R; i++) {
         for (int yx = 1; yx <= 4; yx++) {
            if (Math.abs(i) > 1 || yx > 3) {
               list.add(new StructureBuilder.BlockPlacement(center.offset(i, yx, R), secondary));
               list.add(new StructureBuilder.BlockPlacement(center.offset(i, yx, -R), secondary));
               list.add(new StructureBuilder.BlockPlacement(center.offset(R, yx, i), secondary));
               list.add(new StructureBuilder.BlockPlacement(center.offset(-R, yx, i), secondary));
            }
         }

         if (Math.abs(i) % 2 == 0) {
            list.add(new StructureBuilder.BlockPlacement(center.offset(i, 5, R), trim));
            list.add(new StructureBuilder.BlockPlacement(center.offset(i, 5, -R), trim));
            list.add(new StructureBuilder.BlockPlacement(center.offset(R, 5, i), trim));
            list.add(new StructureBuilder.BlockPlacement(center.offset(-R, 5, i), trim));
         }
      }

      for (int yxx = 1; yxx <= 8; yxx++) {
         list.add(new StructureBuilder.BlockPlacement(center.offset(0, yxx, 0), yxx >= 7 ? light : trim));
      }

      list.add(new StructureBuilder.BlockPlacement(center.offset(1, 8, 0), Blocks.RED_WOOL.defaultBlockState()));
      list.add(new StructureBuilder.BlockPlacement(center.offset(2, 8, 0), Blocks.RED_WOOL.defaultBlockState()));
      list.add(new StructureBuilder.BlockPlacement(center.offset(1, 7, 0), Blocks.RED_WOOL.defaultBlockState()));
      list.add(new StructureBuilder.BlockPlacement(center.offset(0, 1, 1), Blocks.GOLD_BLOCK.defaultBlockState()));
      return list;
   }

   public static record BlockPlacement(BlockPos pos, BlockState state) {
   }

   public static class BuildJob {
      public final ServerLevel world;
      public final UUID ownerUuid;
      public final String label;
      public final BlockPos center;
      public final GodDomain domain;
      public final Queue<StructureBuilder.BlockPlacement> queue;
      public final int blocksPerTick;
      public final Runnable onComplete;
      private int soundTick = 0;

      public BuildJob(
         ServerLevel world,
         UUID ownerUuid,
         String label,
         BlockPos center,
         GodDomain domain,
         List<StructureBuilder.BlockPlacement> blocks,
         int blocksPerTick,
         Runnable onComplete
      ) {
         this.world = world;
         this.ownerUuid = ownerUuid;
         this.label = label;
         this.center = center;
         this.domain = domain;
         this.queue = new ArrayDeque<>(blocks);
         this.blocksPerTick = blocksPerTick;
         this.onComplete = onComplete;
      }
   }
}
