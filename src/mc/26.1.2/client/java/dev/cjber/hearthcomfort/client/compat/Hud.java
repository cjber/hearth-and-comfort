package dev.cjber.hearthcomfort.client.compat;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Hud {
  private Hud() {}

  /**
   * A HUD element that draws with {@code draw}; 26.1.2's HudElement also passes the frame's
   * DeltaTracker, which it does not need.
   */
  public static HudElement element(Consumer<GuiGraphicsExtractor> draw) {
    return (graphics, deltaTracker) -> draw.accept(graphics);
  }
}
