package dev.cjber.hearthcomfort.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class HearthBlock extends BaseHearthBlock {
  public HearthBlock(Properties properties, int burnTicks) {
    super(properties, burnTicks);
  }

  @Override
  protected void consume(ItemStack stack, Player player) {
    stack.consume(1, player);
  }

  @Override
  protected void damageFlint(ItemStack stack, Player player, InteractionHand hand) {
    stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
  }

  @Override
  protected ItemInteractionResult useItemOn(
      ItemStack stack,
      BlockState state,
      Level level,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit) {
    return switch (interact(stack, state, level, pos, player, hand)) {
      case HANDLED -> ItemInteractionResult.SUCCESS;
      case READ -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      case PASS -> ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    };
  }

  @Override
  protected InteractionResult useWithoutItem(
      BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    readLogs(state, level, player);
    return InteractionResult.SUCCESS;
  }
}
