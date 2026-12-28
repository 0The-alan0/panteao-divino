package com.pantheon.item;

import com.pantheon.network.PantheonNetwork;
import com.pantheon.world.KingdomManager;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;

public class CommandBannerItem extends Item {
   public CommandBannerItem(Properties settings) {
      super(settings);
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
      if (!world.isClientSide && user instanceof ServerPlayer serverPlayer) {
         PantheonNetwork.openCommandScreen(serverPlayer);
      }

      return InteractionResultHolder.sidedSuccess(user.getItemInHand(hand), world.isClientSide);
   }

   public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity entity, InteractionHand hand) {
      if (!user.level().isClientSide && user instanceof ServerPlayer serverPlayer && user.isShiftKeyDown()) {
         KingdomManager.setAttackTarget(serverPlayer, entity);
         return InteractionResult.SUCCESS;
      }

      return super.interactLivingEntity(stack, user, entity, hand);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      tooltip.add(Component.literal("Clique direito: Abrir Menu de Ordens").withStyle(ChatFormatting.GOLD));
      tooltip.add(Component.literal("Shift + Clique em um mob: Mandar servos atacarem!").withStyle(ChatFormatting.RED));
   }
}
