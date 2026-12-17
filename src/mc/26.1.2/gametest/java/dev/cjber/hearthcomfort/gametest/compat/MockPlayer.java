package dev.cjber.hearthcomfort.gametest.compat;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;

public final class MockPlayer {
  private MockPlayer() {}

  /** A mock server player in the test level; 26.1.2 has no game type argument. */
  @SuppressWarnings("removal")
  public static ServerPlayer survival(GameTestHelper helper) {
    return helper.makeMockServerPlayerInLevel();
  }
}
