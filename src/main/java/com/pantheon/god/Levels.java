package com.pantheon.god;

import com.pantheon.data.PantheonSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class Levels {
   public static final int MAX = 20;

   public static void addXp(ServerPlayer player, int amount) {
      PantheonSavedData data = PantheonSavedData.get(player.server);
      PantheonSavedData.PlayerData pd = data.getOrCreate(player.getUUID());
      GodType g = pd.god;
      if (!pd.hasChosenGod || g == GodType.ETERNITY) {
         return;
      }
      int i = g.ordinal();
      int level = pd.level(g);
      if (level >= MAX) {
         return;
      }
      pd.xp[i] += amount;
      boolean up = false;
      while (level < MAX && pd.xp[i] >= level + 1) {
         pd.xp[i] -= level + 1;
         level++;
         up = true;
      }
      pd.levels[i] = level;
      data.setDirty();
      if (up) {
         player.displayClientMessage(Component.literal("✦ " + g.displayName + " subiu para o nível " + level + "/" + MAX + "!").withStyle(ChatFormatting.GOLD), false);
         player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
         if (pd.allMaxed()) {
            player.displayClientMessage(Component.literal("✦✦ Todos os deuses no nível 20! Volte à Eternidade para se tornar ela.").withStyle(ChatFormatting.LIGHT_PURPLE), false);
         }
      } else {
         player.displayClientMessage(Component.literal(g.displayName + " nível " + level + " (" + pd.xp[i] + "/" + (level + 1) + ")").withStyle(ChatFormatting.GRAY), true);
      }
   }
}
