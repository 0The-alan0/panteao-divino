package com.pantheon.world;

import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.EternityEntity;
import com.pantheon.entity.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class EternityRealm {
   public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("pantheon", "eternity"));

   public static void enter(ServerPlayer player) {
      ServerLevel realm = player.server.getLevel(KEY);
      if (realm == null) {
         player.displayClientMessage(Component.literal("A dimensão da Eternidade não carregou. Saia e entre no mundo de novo.").withStyle(ChatFormatting.RED), false);
         return;
      }
      if (player.level().dimension() != KEY) {
         PantheonSavedData data = PantheonSavedData.get(player.server);
         PantheonSavedData.PlayerData pd = data.getOrCreate(player.getUUID());
         pd.returnDim = player.level().dimension().location().toString();
         pd.returnX = player.getX();
         pd.returnY = player.getY();
         pd.returnZ = player.getZ();
         data.setDirty();
      }
      int y = realm.getMinBuildHeight() + 3;
      realm.getChunk(0, 0);
      realm.getChunk(0, 1);
      player.teleportTo(realm, 0.5, y, 0.5, 0.0F, -15.0F);
      if (realm.getEntitiesOfClass(EternityEntity.class, new AABB(-20, y - 10, -4, 20, y + 20, 40)).isEmpty()) {
         EternityEntity being = ModEntities.ETERNITY.create(realm);
         if (being != null) {
            being.moveTo(0.5, y - 1.0, 16.5, 180.0F, 0.0F);
            being.setYBodyRot(180.0F);
            being.setYHeadRot(180.0F);
            realm.addFreshEntity(being);
         }
      }
      realm.sendParticles(ParticleTypes.END_ROD, 0.5, y + 4.0, 12.0, 300, 14.0, 6.0, 8.0, 0.02);
      realm.playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.4F, 1.4F);
      player.displayClientMessage(Component.literal("✦ A Eternidade espera por você. Clique nela com o botão direito.").withStyle(ChatFormatting.LIGHT_PURPLE), false);
   }

   public static void leave(ServerPlayer player) {
      PantheonSavedData.PlayerData pd = PantheonSavedData.get(player.server).getOrCreate(player.getUUID());
      ServerLevel target = pd.returnDim.isEmpty() ? null
         : player.server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(pd.returnDim)));
      if (target != null) {
         player.teleportTo(target, pd.returnX, pd.returnY, pd.returnZ, player.getYRot(), 0.0F);
      } else {
         GodRealmManager.returnToOverworld(player);
      }
   }
}
