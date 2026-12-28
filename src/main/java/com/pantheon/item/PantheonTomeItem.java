package com.pantheon.item;

import com.pantheon.network.PantheonNetwork;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;

public class PantheonTomeItem extends Item {
   public PantheonTomeItem(Properties settings) {
      super(settings);
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
      if (!world.isClientSide && user instanceof ServerPlayer serverPlayer) {
         serverPlayer.displayClientMessage(net.minecraft.network.chat.Component.literal("✦ Coma um Coração do Vazio para encontrar a Eternidade."), false);
      }

      return InteractionResultHolder.sidedSuccess(user.getItemInHand(hand), world.isClientSide);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      tooltip.add(Component.literal("O caminho começa no Coração do Vazio").withStyle(ChatFormatting.GOLD));
      tooltip.add(Component.literal("Ou aperte a tecla [G]").withStyle(ChatFormatting.GRAY));
   }
}
