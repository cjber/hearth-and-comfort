package dev.cjber.hearthcomfort.compat;

import net.minecraft.world.level.block.state.BlockBehaviour;

/** Gives a block the stone sounds: 26.1.2 names them as a SoundType. */
public final class StoneSound {
  private StoneSound() {}

  public static BlockBehaviour.Properties apply(BlockBehaviour.Properties properties) {
    return properties.sound(net.minecraft.world.level.block.SoundType.STONE);
  }
}
