package com.pantheon.item;

import com.pantheon.world.EternityRealm;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

// Comer o coracao leva ate a Eternidade.
public class HeartItem extends Item {
   public HeartItem() {
      super(new Properties().stacksTo(16).rarity(Rarity.EPIC).food(new FoodProperties.Builder().alwaysEdible().build()));
   }

   @Override
   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
      ItemStack left = super.finishUsingItem(stack, level, user);
      if (user instanceof ServerPlayer p) {
         EternityRealm.enter(p);
      }
      return left;
   }
}
