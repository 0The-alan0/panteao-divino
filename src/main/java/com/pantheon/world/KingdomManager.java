package com.pantheon.world;

import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.ModEntities;
import com.pantheon.entity.ServantEntity;
import com.pantheon.entity.ServantOrder;
import com.pantheon.god.GodType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

public class KingdomManager {
   private static final Random RAND = new Random();
   public static final int MAX_SERVANTS = 9;

   public static void summonServants(ServerPlayer player, GodType god, int count) {
      ServerLevel world = player.serverLevel();
      int current = (int) getPlayerServants(world, player.getUUID()).stream().filter(x -> !x.isCaptain()).count();
      int allowed = Math.min(count, 9 - current);
      if (allowed <= 0) {
         player.displayClientMessage(Component.literal("✦ Limite máximo de 9 servos atingido!").withStyle(ChatFormatting.YELLOW), true);
      } else {
         for (int i = 0; i < allowed; i++) {
            ServantEntity servant = (ServantEntity)ModEntities.SERVANT.create(world);
            if (servant != null) {
               double angle = (Math.PI * 2) * (double)i / (double)Math.max(1, allowed);
               double x = player.getX() + Math.cos(angle) * 2.5;
               double z = player.getZ() + Math.sin(angle) * 2.5;
               servant.moveTo(x, player.getY(), z, player.getYRot(), 0.0F);
               servant.configure(god, player.getUUID(), false, false);
               world.addFreshEntity(servant);
               world.sendParticles(god.domain.domainParticle(), x, player.getY() + 1.0, z, 12, 0.4, 0.6, 0.4, 0.05);
            }
         }

         world.playSound(null, player.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 1.0F, 1.0F);
         player.displayClientMessage(
            Component.literal("✦ Você invocou " + allowed + "x " + god.servantName + " (" + (current + allowed) + "/9)!").withStyle(ChatFormatting.GOLD), false
         );
      }
   }

   public static void summonCaptain(ServerPlayer player, GodType god) {
      ServerLevel world = player.serverLevel();
      if (getPlayerServants(world, player.getUUID()).stream().anyMatch(ServantEntity::isCaptain)) {
         player.displayClientMessage(Component.literal("✦ Seu capitão já está com você!").withStyle(ChatFormatting.YELLOW), true);
         return;
      }
      ServantEntity captain = ModEntities.SERVANT.create(world);
      if (captain != null) {
         captain.moveTo(player.getX() + 2.0, player.getY(), player.getZ(), player.getYRot(), 0.0F);
         captain.configure(god, player.getUUID(), false, false);
         captain.makeCaptain();
         world.addFreshEntity(captain);
         world.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, captain.getX(), captain.getY() + 1.0, captain.getZ(), 60, 0.4, 0.8, 0.4, 0.3);
         world.playSound(null, player.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 1.0F, 0.8F);
         player.displayClientMessage(Component.literal("✦ " + captain.title() + " chegou!").withStyle(ChatFormatting.GOLD), false);
      }
   }

   public static void setAllServantsOrder(ServerPlayer player, ServantOrder order, BlockPos target) {
      ServerLevel world = player.serverLevel();
      List<ServantEntity> list = getPlayerServants(world, player.getUUID());

      for (ServantEntity s : list) {
         s.setOrder(order, target);
      }

      player.displayClientMessage(
         Component.literal("✦ Ordem enviada para " + list.size() + " servo(s): " + order.label + "!").withStyle(ChatFormatting.AQUA), true
      );
   }

   public static void setAttackTarget(ServerPlayer player, LivingEntity target) {
      ServerLevel world = player.serverLevel();
      List<ServantEntity> list = getPlayerServants(world, player.getUUID());

      for (ServantEntity s : list) {
         s.setTarget(target);
      }

      world.playSound(null, player.blockPosition(), (SoundEvent)SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 1.0F, 1.2F);
      player.displayClientMessage(
         Component.literal("⚔ Seus " + list.size() + " servos avançam contra ").withStyle(ChatFormatting.RED).append(target.getDisplayName()), false
      );
   }

   public static void dismissServants(ServerPlayer player) {
      ServerLevel world = player.serverLevel();
      List<ServantEntity> list = getPlayerServants(world, player.getUUID());

      for (ServantEntity s : list) {
         world.sendParticles(ParticleTypes.CLOUD, s.getX(), s.getY() + 1.0, s.getZ(), 8, 0.3, 0.4, 0.3, 0.02);
         s.discard();
      }

      player.displayClientMessage(Component.literal("✦ " + list.size() + " servo(s) foram dispensados.").withStyle(ChatFormatting.GRAY), true);
   }

   public static void dismissServants(ServerPlayer player, int count) {
      ServerLevel world = player.serverLevel();
      int gone = 0;
      for (ServantEntity s : getPlayerServants(world, player.getUUID())) {
         if (gone < count && !s.isEnemy()) {
            world.sendParticles(ParticleTypes.CLOUD, s.getX(), s.getY() + 1.0, s.getZ(), 8, 0.3, 0.4, 0.3, 0.02);
            s.discard();
            gone++;
         }
      }
      player.displayClientMessage(Component.translatable("msg.pantheon.dismissed", gone).withStyle(ChatFormatting.GRAY), true);
   }

   public static void launchKingdomAttack(ServerPlayer player, GodType playerGod) {
      ServerLevel world = player.serverLevel();
      PantheonSavedData data = PantheonSavedData.get(player.server);
      PantheonSavedData.PlayerData pd = data.getOrCreate(player.getUUID());
      boolean aquatic = playerGod.domain.isAquatic();
      GodType rivalGod = pickRivalGod(playerGod);
      double angle = RAND.nextDouble() * Math.PI * 2.0;
      int dist = 80 + RAND.nextInt(26);
      int tx = player.getBlockX() + (int)(Math.cos(angle) * (double)dist);
      int tz = player.getBlockZ() + (int)(Math.sin(angle) * (double)dist);
      int ty = world.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
      if (aquatic) {
         ty = Math.max(ty - 3, world.getSeaLevel() - 6);
      }

      BlockPos enemyPos = new BlockPos(tx, ty, tz);
      world.getChunk(enemyPos);
      StructureBuilder.buildEnemyKingdomInstant(world, enemyPos, rivalGod.domain, aquatic);

      for (int i = 0; i < 6; i++) {
         ServantEntity guard = (ServantEntity)ModEntities.SERVANT.create(world);
         if (guard != null) {
            double ga = (Math.PI * 2) * (double)i / 6.0;
            guard.moveTo(
               (double)enemyPos.getX() + 0.5 + Math.cos(ga) * 4.5,
               (double)enemyPos.getY() + 1.0,
               (double)enemyPos.getZ() + 0.5 + Math.sin(ga) * 4.5,
               0.0F,
               0.0F
            );
            guard.configure(rivalGod, player.getUUID(), true, false);
            world.addFreshEntity(guard);
         }
      }

      ServantEntity boss = (ServantEntity)ModEntities.SERVANT.create(world);
      if (boss != null) {
         boss.moveTo((double)enemyPos.getX() + 0.5, (double)enemyPos.getY() + 1.0, (double)enemyPos.getZ() + 0.5, 0.0F, 0.0F);
         boss.configure(rivalGod, player.getUUID(), true, true);
         world.addFreshEntity(boss);
      }

      pd.activeEnemyKingdom = enemyPos;
      pd.enemyKingdomGod = rivalGod;
      pd.enemyKingdomAquatic = aquatic;
      data.setDirty();
      List<ServantEntity> army = getPlayerServants(world, player.getUUID());
      if (army.size() < 4) {
         summonServants(player, playerGod, 4 - army.size());
         army = getPlayerServants(world, player.getUUID());
      }

      for (ServantEntity s : army) {
         s.setOrder(ServantOrder.ATTACK_KINGDOM, enemyPos);
      }

      world.playSound(null, player.blockPosition(), (SoundEvent)SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 1.5F, 0.9F);
      String kind = aquatic ? "Reino Subaquático" : "Reino";
      player.displayClientMessage(
         Component.literal(
               "⚔ GUERRA DECLARADA! Um " + kind + " inimigo de " + rivalGod.displayName + " foi localizado em [" + tx + ", " + ty + ", " + tz + "]!"
            )
            .withStyle(new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.BOLD}),
         false
      );
      player.displayClientMessage(
         Component.literal("  Seus " + army.size() + " servos marcharam para atacar! Use /panteao tp_batalha ou o botão no menu [H] para ir até lá!")
            .withStyle(ChatFormatting.YELLOW),
         false
      );
   }

   public static void teleportToEnemyKingdom(ServerPlayer player) {
      PantheonSavedData.PlayerData pd = PantheonSavedData.get(player.server).getOrCreate(player.getUUID());
      if (pd.activeEnemyKingdom == null) {
         player.displayClientMessage(
            Component.literal("✦ Nenhum reino inimigo ativo no momento. Declare guerra primeiro!").withStyle(ChatFormatting.YELLOW), false
         );
      } else {
         ServerLevel world = player.serverLevel();
         BlockPos target = pd.activeEnemyKingdom;
         player.teleportTo(world, (double)target.getX() + 0.5, (double)target.getY() + 2.0, (double)target.getZ() + 12.5, 180.0F, 0.0F);
         List<ServantEntity> army = getPlayerServants(world, player.getUUID());

         for (int i = 0; i < army.size(); i++) {
            ServantEntity s = army.get(i);
            double offset = ((double)i - (double)army.size() / 2.0) * 1.5;
            s.moveTo((double)target.getX() + 0.5 + offset, (double)target.getY() + 1.5, (double)target.getZ() + 9.5, 180.0F, 0.0F);
            s.setOrder(ServantOrder.ATTACK_KINGDOM, target);
         }

         player.displayClientMessage(
            Component.literal("⚔ Você e seu exército chegaram ao Reino Inimigo! Vitória ao derrotar todos os guardas!")
               .withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}),
            false
         );
      }
   }

   public static void onEnemyGuardKilled(ServerLevel world, BlockPos deathPos, UUID targetPlayerUuid) {
      if (targetPlayerUuid != null) {
         PantheonSavedData data = PantheonSavedData.get(world.getServer());
         PantheonSavedData.PlayerData pd = data.getOrCreate(targetPlayerUuid);
         if (pd.activeEnemyKingdom != null) {
            AABB box = new AABB(pd.activeEnemyKingdom).inflate(36.0);
            List<ServantEntity> remaining = world.getEntitiesOfClass(ServantEntity.class, box, ServantEntity::isEnemy);
            long alive = remaining.stream().filter(LivingEntity::isAlive).count();
            ServerPlayer player = world.getServer().getPlayerList().getPlayer(targetPlayerUuid);
            if (alive == 0L) {
               BlockPos wonPos = pd.activeEnemyKingdom;
               GodType enemyGod = pd.enemyKingdomGod != null ? pd.enemyKingdomGod : GodType.HADES;
               pd.activeEnemyKingdom = null;
               pd.enemyKingdomGod = null;
               pd.kingdomsConquered++;
               if (player != null) {
                  com.pantheon.god.Levels.addXp(player, 40);
               }
               data.setDirty();
               world.sendParticles(
                  ParticleTypes.TOTEM_OF_UNDYING, (double)wonPos.getX(), (double)(wonPos.getY() + 3), (double)wonPos.getZ(), 80, 3.0, 2.0, 3.0, 0.25
               );
               world.playSound(null, wonPos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.5F, 1.0F);
               if (player != null) {
                  player.giveExperienceLevels(5);
                  player.getInventory().add(new ItemStack(Items.DIAMOND, 6));
                  player.getInventory().add(new ItemStack(Items.GOLD_INGOT, 12));
                  player.displayClientMessage(
                     Component.literal("♛ VITÓRIA! Você conquistou o reino de " + enemyGod.displayName + "! (+6 Diamantes, +12 Ouros, +5 Níveis)")
                        .withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}),
                     false
                  );
                  player.displayClientMessage(
                     Component.literal("  Total de reinos conquistados: " + pd.kingdomsConquered).withStyle(ChatFormatting.GREEN), false
                  );
                  setAllServantsOrder(player, ServantOrder.FOLLOW, null);
               }
            } else if (player != null) {
               player.displayClientMessage(Component.literal("⚔ Guardas inimigos restantes no reino: " + alive).withStyle(ChatFormatting.RED), true);
            }
         }
      }
   }

   public static List<ServantEntity> getPlayerServants(ServerLevel world, UUID ownerUuid) {
      List<ServantEntity> out = new ArrayList<>();

      for (Entity e : world.getAllEntities()) {
         if (e instanceof ServantEntity) {
            ServantEntity s = (ServantEntity)e;
            if (!s.isEnemy() && ownerUuid.equals(s.getOwnerUuid())) {
               out.add(s);
            }
         }
      }

      return out;
   }

   private static GodType pickRivalGod(GodType playerGod) {
      List<GodType> candidates = new ArrayList<>();

      for (GodType g : GodType.values()) {
         if (g != playerGod && !g.isCosmic() && !g.isVanilla() && (playerGod.domain.isAquatic() ? g.domain.isAquatic() || g == GodType.HADES : g.domain != playerGod.domain)) {
            candidates.add(g);
         }
      }

      return candidates.get(RAND.nextInt(candidates.size()));
   }
}
