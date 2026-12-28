package com.pantheon.item;

import com.pantheon.data.PantheonSavedData;
import com.pantheon.god.GodPowers;
import com.pantheon.god.GodType;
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

public class DivineScepterItem extends Item {
   public DivineScepterItem(Properties settings) {
      super(settings);
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
      ItemStack stack = user.getItemInHand(hand);
      if (!world.isClientSide && user instanceof ServerPlayer serverPlayer) {
         if (user.isShiftKeyDown()) {
            PantheonNetwork.openCommandScreen(serverPlayer);
         } else {
            GodType god = PantheonSavedData.get(serverPlayer.server).getPlayerGod(serverPlayer.getUUID());
            GodPowers.castActivePower(serverPlayer, god);
         }
      }

      return InteractionResultHolder.sidedSuccess(stack, world.isClientSide);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      tooltip.add(Component.literal("Clique direito: Usar Poder Divino").withStyle(ChatFormatting.GOLD));
      tooltip.add(Component.literal("Shift + Clique direito: Menu de Ordens").withStyle(ChatFormatting.AQUA));
   }
}
