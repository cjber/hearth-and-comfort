package dev.cjber.hearthcomfort.gametest.compat;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

@SuppressWarnings("UnstableApiUsage")
public final class Singleplayer {
  private Singleplayer() {}

  /**
   * Waits until the client has rendered the chunks around the player; 26.4 reaches them through the
   * connection.
   */
  public static void waitForChunksRender(TestSingleplayerContext world) {
    world.getConnection().waitForChunksRender();
  }
}
