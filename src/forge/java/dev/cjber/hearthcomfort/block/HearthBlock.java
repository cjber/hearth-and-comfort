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
    if (!player.getAbilities().instabuild) stack.shrink(1);
  }

  @Override
  protected void damageFlint(ItemStack stack, Player player, InteractionHand hand) {
    stack.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
  }

  @SuppressWarnings("deprecation")
  @Override
  public InteractionResult use(
      BlockState state,
      Level level,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit) {
    Action action = interact(player.getItemInHand(hand), state, level, pos, player, hand);
    if (action == Action.PASS) return InteractionResult.PASS;
    if (action == Action.READ) readLogs(state, level, player);
    return InteractionResult.sidedSuccess(level.isClientSide());
  }
}
