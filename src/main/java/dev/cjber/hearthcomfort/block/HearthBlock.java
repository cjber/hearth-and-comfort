package dev.cjber.hearthcomfort.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A stone fireplace. It holds up to {@link #MAX_LOGS} logs, is lit with flint and steel or a fire
 * charge, and burns one log per {@code burnTicks}. While lit it is a fire and a comfort kind of its
 * own.
 */
public final class HearthBlock extends Block {
  public static final int MAX_LOGS = 4;
  public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
  public static final BooleanProperty LIT = BlockStateProperties.LIT;
  public static final IntegerProperty LOGS = IntegerProperty.create("logs", 0, MAX_LOGS);

  private final int burnTicks;

  public HearthBlock(Properties properties, int burnTicks) {
    super(properties);
    this.burnTicks = burnTicks;
    registerDefaultState(
        stateDefinition
            .any()
            .setValue(FACING, Direction.NORTH)
            .setValue(LIT, false)
            .setValue(LOGS, 0));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING, LIT, LOGS);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
  }

  @Override
  protected void onPlace(
      BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
    if (state.getValue(LIT) && !level.isClientSide()) {
      level.scheduleTick(pos, this, burnTicks);
    }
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
    int logs = state.getValue(LOGS);
    if (stack.is(ItemTags.LOGS_THAT_BURN)) {
      if (logs >= MAX_LOGS) {
        return InteractionResult.TRY_WITH_EMPTY_HAND;
      }
      level.setBlock(pos, state.setValue(LOGS, logs + 1), Block.UPDATE_ALL);
      level.playSound(null, pos, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 1.0F, 1.0F);
      stack.consume(1, player);
      return InteractionResult.SUCCESS;
    }
    boolean flint = stack.is(Items.FLINT_AND_STEEL);
    boolean lighter = flint || stack.is(Items.FIRE_CHARGE);
    if (lighter && logs > 0 && !state.getValue(LIT)) {
      level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
      level.playSound(
          null,
          pos,
          flint ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRECHARGE_USE,
          SoundSource.BLOCKS,
          1.0F,
          1.0F);
      if (flint) {
        stack.hurtAndBreak(1, player, hand);
      } else {
        stack.consume(1, player);
      }
      return InteractionResult.SUCCESS;
    }
    // TRY_WITH_EMPTY_HAND reads the log count and ends the click, so anything that is not for the
    // hearth passes through to be placed, eaten or drunk as usual.
    return stack.isEmpty() || lighter
        ? InteractionResult.TRY_WITH_EMPTY_HAND
        : InteractionResult.PASS;
  }

  @Override
  protected InteractionResult useWithoutItem(
      BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    if (!level.isClientSide()) {
      int logs = state.getValue(LOGS);
      player.sendOverlayMessage(
          Component.translatable(
              state.getValue(LIT)
                  ? "message.hearthcomfort.hearth_lit"
                  : "message.hearthcomfort.hearth",
              logs));
    }
    return InteractionResult.SUCCESS;
  }

  @Override
  protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    if (!state.getValue(LIT)) {
      return;
    }
    int logs = state.getValue(LOGS) - 1;
    if (logs <= 0) {
      level.setBlock(pos, state.setValue(LIT, false).setValue(LOGS, 0), Block.UPDATE_ALL);
      level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.0F);
      return;
    }
    level.setBlock(pos, state.setValue(LOGS, logs), Block.UPDATE_ALL);
    level.scheduleTick(pos, this, burnTicks);
  }

  @Override
  public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    if (!state.getValue(LIT)) {
      return;
    }
    if (random.nextInt(10) == 0) {
      level.playLocalSound(
          pos,
          SoundEvents.CAMPFIRE_CRACKLE,
          SoundSource.BLOCKS,
          0.5F,
          0.9F + random.nextFloat() * 0.2F,
          false);
    }
    Direction front = state.getValue(FACING);
    double x = pos.getX() + 0.5 + front.getStepX() * 0.45;
    double z = pos.getZ() + 0.5 + front.getStepZ() * 0.45;
    if (random.nextInt(3) == 0) {
      level.addParticle(
          net.minecraft.core.particles.ParticleTypes.SMOKE, x, pos.getY() + 1.0, z, 0.0, 0.03, 0.0);
    }
  }
}
