package dev.cjber.hearthcomfort.compat;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;

public final class Roof {
  private Roof() {}

  /** Whether a block counts as a roof overhead: it stops movement, as a ceiling does. */
  public static boolean covers(BlockState state) {
    return state.is(BlockTags.BLOCKS_MOTION);
  }
}
