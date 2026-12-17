package dev.cjber.hearthcomfort.compat;

import net.minecraft.world.level.block.state.BlockState;

public final class Roof {
  private Roof() {}

  /**
   * Whether a block counts as a roof overhead: it stops movement, as a ceiling does. 26.1.2 has no
   * blocks_motion tag yet; this method is what 26.4's tag replaced. Mojang marks it deprecated, as
   * it does other block state shortcuts, and 26.1.2 has nothing newer for it.
   */
  @SuppressWarnings("deprecation")
  public static boolean covers(BlockState state) {
    return state.blocksMotion();
  }
}
