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

   public BlockPos inferno = null;
   public int altarOrder = 0;
   public boolean gateOpen = false;
   public final java.util.Set<String> builtRealms = new java.util.HashSet<>();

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

   public java.util.Collection<PlayerData> everyone() {
      return this.players.values();
   }

   public GodType getPlayerGod(UUID uuid) {
      return this.getOrCreate(uuid).god;
   }

   public static PantheonSavedData readNbt(CompoundTag nbt, Provider lookup) {
      PantheonSavedData state = new PantheonSavedData();
      ListTag list = nbt.getList("Players", 10);
      if (nbt.contains("Inferno")) {
         state.inferno = BlockPos.of(nbt.getLong("Inferno"));
         state.altarOrder = nbt.getInt("AltarOrder");
         state.gateOpen = nbt.getBoolean("GateOpen");
      }
      for (String id : nbt.getString("Realms").split(",")) {
         state.builtRealms.add(id);
      }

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

         for (GodType t : GodType.values()) {
            d.levels[t.ordinal()] = p.getInt("Lv_" + t.id);
            d.xp[t.ordinal()] = p.getInt("Xp_" + t.id);
         }
         d.returnDim = p.getString("ReturnDim");
         d.servantOf = p.getString("ServantOf");
         d.eye = p.getInt("Eye");
         d.eyeArt = p.getString("EyeArt");
         d.samsara = p.getBoolean("Samsara");
         d.form = p.getInt("Form");
         d.master = p.getString("Master");
         d.captain = p.getBoolean("Captain");
         d.name = p.getString("Name");
         d.returnX = p.getDouble("ReturnX");
         d.returnY = p.getDouble("ReturnY");
         d.returnZ = p.getDouble("ReturnZ");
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

         for (GodType t : GodType.values()) {
            p.putInt("Lv_" + t.id, d.levels[t.ordinal()]);
            p.putInt("Xp_" + t.id, d.xp[t.ordinal()]);
         }
         p.putString("ReturnDim", d.returnDim);
         p.putString("ServantOf", d.servantOf);
         p.putInt("Eye", d.eye);
         p.putString("EyeArt", d.eyeArt);
         p.putBoolean("Samsara", d.samsara);
         p.putInt("Form", d.form);
         p.putString("Master", d.master);
         p.putBoolean("Captain", d.captain);
         p.putString("Name", d.name);
         p.putDouble("ReturnX", d.returnX);
         p.putDouble("ReturnY", d.returnY);
         p.putDouble("ReturnZ", d.returnZ);
         list.add(p);
      }

      nbt.put("Players", list);
      if (this.inferno != null) {
         nbt.putLong("Inferno", this.inferno.asLong());
         nbt.putInt("AltarOrder", this.altarOrder);
         nbt.putBoolean("GateOpen", this.gateOpen);
      }
      nbt.putString("Realms", String.join(",", this.builtRealms));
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
      public final int[] levels = new int[GodType.values().length];
      public final int[] xp = new int[GodType.values().length];
      public String returnDim = "";
      public String servantOf = "";
      public int eye = 0;
      public String eyeArt = "";
      public boolean samsara = false;   // venceu o boss
      public int form = 0;              // 0 morte, 1 vida
      public String master = "";
      public boolean captain = false;
      public String name = "";
      public double returnX, returnY, returnZ;

      public int level(GodType g) {
         return Math.max(1, this.levels[g.ordinal()]);
      }

      // Cosmos: pelo menos 3 deuses no nivel 10
      public boolean cosmosUnlocked() {
         int n = 0;
         for (GodType g : GodType.values()) {
            if (!g.isCosmic() && !g.isVanilla() && this.level(g) >= 10) {
               n++;
            }
         }
         return n >= 3;
      }
   }
}
