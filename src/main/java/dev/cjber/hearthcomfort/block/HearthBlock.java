package dev.cjber.hearthcomfort.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
    stack.hurtAndBreak(1, player, hand);
  }

  @Override
  protected InteractionResult useItemOn(
      ItemStack stack,
      BlockState state,
      Level level,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit) {
    return switch (interact(stack, state, level, pos, player, hand)) {
      case HANDLED -> InteractionResult.SUCCESS;
      case READ -> InteractionResult.TRY_WITH_EMPTY_HAND;
      case PASS -> InteractionResult.PASS;
    };
  }

  @Override
  protected InteractionResult useWithoutItem(
      BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    readLogs(state, level, player);
    return InteractionResult.SUCCESS;
  }
}
