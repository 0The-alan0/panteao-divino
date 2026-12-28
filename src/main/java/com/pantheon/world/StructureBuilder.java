package com.pantheon.world;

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
            () -> KingdomManager.setAllServantsOrder(player, ServantOrder.GUARD, origin)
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

      BlockPos flag = center.offset(0, 11, 9);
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

      for (ServantEntity s : mine) {
         s.setOrder(ServantOrder.WORK_BUILD, site);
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
            BlockState b = x == 0 && y == 4 ? light : (edge ? trim : detail);
            list.add(new StructureBuilder.BlockPlacement(center.offset(x, y, -1), b));
         }
      }

      list.add(new StructureBuilder.BlockPlacement(center.offset(-1, 6, -1), trim));
      list.add(new StructureBuilder.BlockPlacement(center.offset(0, 6, -1), light));
      list.add(new StructureBuilder.BlockPlacement(center.offset(1, 6, -1), trim));
      return list;
   }

   public static List<StructureBuilder.BlockPlacement> generateCastle(BlockPos center, GodDomain d, Direction face) {
      List<StructureBuilder.BlockPlacement> list = new ArrayList<>();
      BlockState primary = d.primaryBlock.defaultBlockState();
      BlockState secondary = d.secondaryBlock.defaultBlockState();
      BlockState trim = d.trimBlock.defaultBlockState();
      BlockState light = d.lightBlock.defaultBlockState();
      BlockState carpet = d.carpetBlock.defaultBlockState();
      BlockState interiorAir = Blocks.AIR.defaultBlockState();
      int R = 9;

      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            list.add(new StructureBuilder.BlockPlacement(center.offset(x, -1, z), secondary));
            list.add(new StructureBuilder.BlockPlacement(center.offset(x, 0, z), Math.abs(x) <= 1 && z >= 0 ? carpet : primary));

            for (int y = 1; y <= 10; y++) {
               if (Math.abs(x) < R && Math.abs(z) < R) {
                  list.add(new StructureBuilder.BlockPlacement(center.offset(x, y, z), interiorAir));
               }
            }
         }
      }

      for (int i = -R; i <= R; i++) {
         for (int yx = 1; yx <= 8; yx++) {
            list.add(new StructureBuilder.BlockPlacement(center.offset(i, yx, -R), yx == 8 ? trim : primary));
            if (Math.abs(i) > 2 || yx > 4) {
               list.add(new StructureBuilder.BlockPlacement(center.offset(i, yx, R), yx == 8 ? trim : primary));
            }

            list.add(new StructureBuilder.BlockPlacement(center.offset(-R, yx, i), yx == 8 ? trim : primary));
            list.add(new StructureBuilder.BlockPlacement(center.offset(R, yx, i), yx == 8 ? trim : primary));
         }

         if (Math.abs(i) % 2 == 0) {
            list.add(new StructureBuilder.BlockPlacement(center.offset(i, 9, -R), trim));
            list.add(new StructureBuilder.BlockPlacement(center.offset(i, 9, R), trim));
            list.add(new StructureBuilder.BlockPlacement(center.offset(-R, 9, i), trim));
            list.add(new StructureBuilder.BlockPlacement(center.offset(R, 9, i), trim));
         }
      }

      list.add(new StructureBuilder.BlockPlacement(center.offset(-3, 4, R), light));
      list.add(new StructureBuilder.BlockPlacement(center.offset(3, 4, R), light));
      int[][] corners = new int[][]{{-R, -R}, {R, -R}, {-R, R}, {R, R}};

      for (int[] c : corners) {
         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
               boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;

               for (int yx = 1; yx <= 12; yx++) {
                  if (wall || yx == 12) {
                     BlockPos p = center.offset(c[0] + dx, yx, c[1] + dz);
                     list.add(new StructureBuilder.BlockPlacement(p, yx == 12 ? trim : secondary));
                  }
               }

               if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                  list.add(new StructureBuilder.BlockPlacement(center.offset(c[0] + dx, 13, c[1] + dz), light));
               }
            }
         }
      }

      BlockState roofBlock = d.isAquatic() ? Blocks.CYAN_STAINED_GLASS.defaultBlockState() : trim;

      for (int x = -6; x <= 6; x++) {
         for (int z = -7; z <= 3; z++) {
            boolean rim = Math.abs(x) == 6 || z == -7 || z == 3;
            if (rim) {
               list.add(new StructureBuilder.BlockPlacement(center.offset(x, 9, z), primary));
            }

            list.add(new StructureBuilder.BlockPlacement(center.offset(x, 10, z), x != 0 && z != -2 ? roofBlock : light));
         }
      }

      list.addAll(generateGiantThrone(center.offset(0, 0, -2), d, Direction.SOUTH));
      return list;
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
