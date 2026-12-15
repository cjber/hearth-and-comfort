package dev.cjber.hearthcomfort.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Shows the current comfort score beside the hotbar while the player is at home. */
final class ComfortHud implements HudElement {
  private static final int TEXT_COLOR = 0xFFFFFFFF;

  @Override
  public void extractRenderState(GuiGraphicsExtractor graphics) {
    if (!ClientComfortState.atHome()) {
      return;
    }

    Minecraft minecraft = Minecraft.getInstance();
    Font font = minecraft.font;
    Component text =
        Component.translatable("hud.hearthcomfort.comfort", ClientComfortState.comfort());
    int textWidth = font.width(text);
    int x = graphics.guiWidth() / 2 + 91 + 30 + 4;
    if (x + textWidth > graphics.guiWidth() - 2) {
      x = graphics.guiWidth() - textWidth - 2;
    }
    int y = graphics.guiHeight() - 22 + 7;
    graphics.text(font, text, x, y, TEXT_COLOR, true);
  }
}
