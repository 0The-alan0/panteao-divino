package com.pantheon.world;

import com.pantheon.god.GodType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class GodRealmManager {
   public static void teleportToGodRealm(ServerPlayer player, GodType god) {
      Bifrost.travel(player, god == GodType.THOR ? com.pantheon.god.GodDomain.ASGARD : god.domain);
   }

   public static void returnToOverworld(ServerPlayer player) {
      Bifrost.travel(player, null);
   }
}
