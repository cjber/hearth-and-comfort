package dev.cjber.hearthcomfort.compat;

import net.minecraft.world.level.block.state.BlockState;

public final class Roof {
  private Roof() {}

  @SuppressWarnings("deprecation")
  public static boolean covers(BlockState state) {
    return state.blocksMotion();
  }
}
