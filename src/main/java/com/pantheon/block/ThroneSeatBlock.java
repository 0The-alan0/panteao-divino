package com.pantheon.block;

import com.pantheon.entity.ModEntities;
import com.pantheon.entity.SeatEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

public class ThroneSeatBlock extends Block {
   public ThroneSeatBlock(Properties settings) {
      super(settings);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
      if (!world.isClientSide) {
         if (player.isPassenger()) {
            return InteractionResult.PASS;
         }

         AABB seatBox = new AABB(pos).inflate(0.5);
         List<SeatEntity> existing = world.getEntitiesOfClass(SeatEntity.class, seatBox, e -> true);
         SeatEntity seat;
         if (!existing.isEmpty()) {
            seat = existing.get(0);
            if (seat.isVehicle()) {
               return InteractionResult.FAIL;
            }
         } else {
            seat = (SeatEntity)ModEntities.SEAT.create(world);
            if (seat == null) {
               return InteractionResult.FAIL;
            }

            seat.moveTo((double)pos.getX() + 0.5, (double)pos.getY() + 0.55, (double)pos.getZ() + 0.5, player.getYRot(), 0.0F);
            world.addFreshEntity(seat);
         }

         player.startRiding(seat, true);
         player.displayClientMessage(Component.literal("♛ Você sentou no Trono Divino! (Aperte Shift para levantar)").withStyle(ChatFormatting.GOLD), true);
      }

      return InteractionResult.SUCCESS;
   }
}
