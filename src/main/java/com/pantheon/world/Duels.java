package com.pantheon.world;

import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.ModEntities;
import com.pantheon.entity.ServantEntity;
import com.pantheon.god.GodType;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

// Quem come a comida de um deus precisa lutar com ele:
// tirar metade da vida dele vale servo; quase mata-lo vale capitao.
public final class Duels {
   private static final int TIME = 20 * 90;
   private static final Map<UUID, Duel> ACTIVE = new HashMap<>();

   private static final class Duel {
      final UUID god;
      final GodType type;
      final ServerLevel world;
      float lowest = 1.0F;
      int age;

      Duel(UUID god, GodType type, ServerLevel world) {
         this.god = god;
         this.type = type;
         this.world = world;
      }
   }

   private static void msg(ServerPlayer p, String key, Object... args) {
      p.displayClientMessage(Component.translatable(key, args).withStyle(ChatFormatting.GOLD), false);
   }

   public static void challenge(ServerPlayer god, ServerPlayer mortal, GodType type) {
      ACTIVE.put(mortal.getUUID(), new Duel(god.getUUID(), type, god.serverLevel()));
      msg(god, "duel.pantheon.start_god", mortal.getDisplayName());
      msg(mortal, "duel.pantheon.start_mortal", god.getDisplayName());
   }

   public static void challenge(ServerPlayer god, LivingEntity npc, GodType type) {
      ServerLevel world = (ServerLevel) npc.level();
      ServantEntity s = ModEntities.SERVANT.create(world);
      if (s == null) {
         return;
      }
      s.moveTo(npc.getX(), npc.getY(), npc.getZ(), npc.getYRot(), 0.0F);
      s.configure(type, god.getUUID(), true, false);
      s.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(16.0);
      s.getAttribute(Attributes.MAX_HEALTH).setBaseValue(80.0);
      s.setHealth(80.0F);
      s.setCustomName(Component.translatable("duel.pantheon.challenger"));
      s.setTarget(god);
      world.addFreshEntity(s);
      npc.discard();
      ACTIVE.put(s.getUUID(), new Duel(god.getUUID(), type, world));
      msg(god, "duel.pantheon.start_god", s.getDisplayName());
   }

   public static void tick(MinecraftServer server) {
      for (var it = ACTIVE.entrySet().iterator(); it.hasNext(); ) {
         var e = it.next();
         Duel d = e.getValue();
         ServerPlayer god = server.getPlayerList().getPlayer(d.god);
         ServerPlayer player = server.getPlayerList().getPlayer(e.getKey());
         LivingEntity rival = player != null ? player : d.world.getEntity(e.getKey()) instanceof LivingEntity l ? l : null;
         if (god == null) {
            it.remove();
            continue;
         }
         d.lowest = Math.min(d.lowest, god.getHealth() / god.getMaxHealth());
         if (rival instanceof ServantEntity s && god.isAlive()) {
            s.setTarget(god);
         }
         boolean over = ++d.age >= TIME || rival == null || !rival.isAlive() || !god.isAlive() || d.lowest <= 0.15F;
         if (over) {
            finish(server, god, rival, d);
            it.remove();
         }
      }
   }

   private static void finish(MinecraftServer server, ServerPlayer god, LivingEntity rival, Duel d) {
      boolean alive = rival != null && rival.isAlive();
      if (d.lowest > 0.5F) {
         msg(god, "duel.pantheon.failed");
         if (rival instanceof ServantEntity s) {
            s.discard();
         }
         return;
      }
      boolean captain = d.lowest <= 0.15F;
      String rank = captain ? "duel.pantheon.captain" : "duel.pantheon.servant";
      if (rival instanceof ServerPlayer p) {
         PantheonSavedData data = PantheonSavedData.get(server);
         PantheonSavedData.PlayerData pd = data.getOrCreate(p.getUUID());
         pd.master = god.getUUID().toString();
         pd.captain = captain;
         pd.name = p.getGameProfile().getName();
         pd.servantOf = d.type.id;
         data.setDirty();
         msg(p, "duel.pantheon.you_are", Component.translatable(rank), god.getDisplayName());
         msg(god, "duel.pantheon.now_is", p.getDisplayName(), Component.translatable(rank));
      } else if (alive && rival instanceof ServantEntity s) {
         s.setTarget(null);
         s.configure(d.type, god.getUUID(), false, false);
         if (captain) {
            s.makeCaptain();
         }
         s.setHealth(s.getMaxHealth());
         msg(god, "duel.pantheon.now_is", s.getDisplayName(), Component.translatable(rank));
      }
   }
}
