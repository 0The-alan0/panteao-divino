package com.pantheon.item;

import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.CitizenEntity;
import com.pantheon.entity.ModEntities;
import com.pantheon.entity.ServantEntity;
import com.pantheon.god.GodType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

// Comida de cada deus. Um mortal que come fica forte e vira servo dele.
public class GodFoodItem extends Item {
   private final GodType god;

   public GodFoodItem(GodType god) {
      super(new Properties().rarity(Rarity.RARE).food(new FoodProperties.Builder().nutrition(8).saturationModifier(1.0F).alwaysEdible().build()));
      this.god = god;
   }

   @Override
   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
      if (user instanceof ServerPlayer p) {
         PantheonSavedData data = PantheonSavedData.get(p.server);
         PantheonSavedData.PlayerData pd = data.getOrCreate(p.getUUID());
         int time = 1200;
         if (!pd.hasChosenGod) {
            pd.servantOf = this.god.id;
            data.setDirty();
            time = 12000;
            p.displayClientMessage(Component.literal("✦ Você agora é um servo de " + this.god.displayName + "!").withStyle(ChatFormatting.GOLD), false);
         } else if (pd.god != this.god) {
            time = 400;
         }
         for (ServerPlayer god : p.server.getPlayerList().getPlayers()) {
            PantheonSavedData.PlayerData gd = data.getOrCreate(god.getUUID());
            if (god != p && gd.hasChosenGod && gd.god == this.god && god.level() == p.level() && god.distanceTo(p) < 32) {
               com.pantheon.world.Duels.challenge(god, p, this.god);
               break;
            }
         }
         p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, time, pd.hasChosenGod ? 1 : 3));
         p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, time, pd.hasChosenGod ? 0 : 2));
         p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, time, 1));
         p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
      }
      return super.finishUsingItem(stack, level, user);
   }

   // Dar a comida a um aldeao ou morador transforma ele em seu servo.
   @Override
   public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
      if (!(target instanceof Villager || target instanceof CitizenEntity)) {
         return InteractionResult.PASS;
      }
      if (player instanceof ServerPlayer giver) {
         PantheonSavedData.PlayerData pd = PantheonSavedData.get(giver.server).getOrCreate(giver.getUUID());
         if (!pd.hasChosenGod || pd.god != this.god) {
            return InteractionResult.PASS;
         }
         com.pantheon.world.Duels.challenge(giver, target, this.god);
         stack.shrink(1);
      }
      return InteractionResult.sidedSuccess(player.level().isClientSide);
   }
}
