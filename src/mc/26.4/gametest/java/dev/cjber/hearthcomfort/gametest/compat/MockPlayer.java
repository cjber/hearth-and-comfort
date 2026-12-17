package dev.cjber.hearthcomfort.gametest.compat;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public final class MockPlayer {
  private MockPlayer() {}

  /** A survival-mode mock server player; 26.4 takes the game type. */
  public static ServerPlayer survival(GameTestHelper helper) {
    return (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
  }
}
