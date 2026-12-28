package com.pantheon.data;

import com.pantheon.god.GodType;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public class PantheonSavedData extends SavedData {
   private static final String NAME = "pantheon_divino_data";
   private final Map<UUID, PantheonSavedData.PlayerData> players = new HashMap<>();
   public static final Factory<PantheonSavedData> TYPE = new Factory<>(PantheonSavedData::new, PantheonSavedData::readNbt, null);

   public static PantheonSavedData get(MinecraftServer server) {
      ServerLevel overworld = server.getLevel(Level.OVERWORLD);
      return overworld == null ? new PantheonSavedData() : (PantheonSavedData)overworld.getDataStorage().computeIfAbsent(TYPE, "pantheon_divino_data");
   }

   public PantheonSavedData.PlayerData getOrCreate(UUID uuid) {
      return this.players.computeIfAbsent(uuid, k -> new PantheonSavedData.PlayerData());
   }

   public void setPlayerGod(UUID uuid, GodType god) {
      PantheonSavedData.PlayerData data = this.getOrCreate(uuid);
      data.god = god;
      data.hasChosenGod = true;
      this.setDirty();
   }

   public GodType getPlayerGod(UUID uuid) {
      return this.getOrCreate(uuid).god;
   }

   public static PantheonSavedData readNbt(CompoundTag nbt, Provider lookup) {
      PantheonSavedData state = new PantheonSavedData();
      ListTag list = nbt.getList("Players", 10);

      for (int i = 0; i < list.size(); i++) {
         CompoundTag p = list.getCompound(i);
         UUID uuid = p.getUUID("UUID");
         PantheonSavedData.PlayerData d = new PantheonSavedData.PlayerData();
         GodType g = GodType.fromId(p.getString("God"));
         if (g != null) {
            d.god = g;
         }

         d.hasChosenGod = p.getBoolean("HasChosen");
         d.starterKitGiven = p.getBoolean("StarterKit");
         d.kingdomsConquered = p.getInt("Conquered");
         if (p.contains("EnemyX")) {
            d.activeEnemyKingdom = new BlockPos(p.getInt("EnemyX"), p.getInt("EnemyY"), p.getInt("EnemyZ"));
            d.enemyKingdomGod = GodType.fromId(p.getString("EnemyGod"));
            d.enemyKingdomAquatic = p.getBoolean("EnemyAquatic");
         }

         state.players.put(uuid, d);
      }

      return state;
   }

   public CompoundTag save(CompoundTag nbt, Provider lookup) {
      ListTag list = new ListTag();

      for (Entry<UUID, PantheonSavedData.PlayerData> e : this.players.entrySet()) {
         CompoundTag p = new CompoundTag();
         PantheonSavedData.PlayerData d = e.getValue();
         p.putUUID("UUID", e.getKey());
         p.putString("God", d.god.id);
         p.putBoolean("HasChosen", d.hasChosenGod);
         p.putBoolean("StarterKit", d.starterKitGiven);
         p.putInt("Conquered", d.kingdomsConquered);
         if (d.activeEnemyKingdom != null) {
            p.putInt("EnemyX", d.activeEnemyKingdom.getX());
            p.putInt("EnemyY", d.activeEnemyKingdom.getY());
            p.putInt("EnemyZ", d.activeEnemyKingdom.getZ());
            p.putString("EnemyGod", d.enemyKingdomGod != null ? d.enemyKingdomGod.id : GodType.HADES.id);
            p.putBoolean("EnemyAquatic", d.enemyKingdomAquatic);
         }

         list.add(p);
      }

      nbt.put("Players", list);
      return nbt;
   }

   public static class PlayerData {
      public GodType god = GodType.ANUBIS;
      public boolean hasChosenGod = false;
      public boolean starterKitGiven = false;
      public int kingdomsConquered = 0;
      public BlockPos activeEnemyKingdom = null;
      public GodType enemyKingdomGod = null;
      public boolean enemyKingdomAquatic = false;
   }
}
