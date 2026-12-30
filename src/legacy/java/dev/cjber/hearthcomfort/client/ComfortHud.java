package dev.cjber.hearthcomfort.client;

import dev.cjber.hearthcomfort.HearthComfort;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;

/** Shows comfort, rest progress and the Rested timer beside the hotbar while at home. */
final class ComfortHud {
  private static final int TEXT_COLOR = 0xFFFFFFFF;

  static void draw(GuiGraphics graphics) {
    if (!ClientComfortState.atHome()) {
      return;
    }

    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.options.hideGui || minecraft.player == null || minecraft.level == null) return;
    Font font = minecraft.font;
    int y = graphics.guiHeight() - 22 + 7;
    drawLine(
        graphics,
        font,
        Component.translatable("hud.hearthcomfort.comfort", ClientComfortState.comfort()),
        y);

    MobEffectInstance rested = HearthComfort.rested(minecraft.player);
    if (rested != null) {
      Component time = ClientEvents.duration(rested);
      drawLine(graphics, font, Component.translatable("hud.hearthcomfort.rested", time), y - 10);
    } else if (ClientComfortState.restSecondsLeft() > 0) {
      drawLine(
          graphics,
          font,
          Component.translatable("hud.hearthcomfort.resting", ClientComfortState.restSecondsLeft()),
          y - 10);
    }
  }

  private static void drawLine(GuiGraphics graphics, Font font, Component text, int y) {
    int textWidth = font.width(text);
    int x = graphics.guiWidth() / 2 + 91 + 30 + 4;
    if (x + textWidth > graphics.guiWidth() - 2) {
      x = graphics.guiWidth() - textWidth - 2;
    }
    graphics.drawString(font, text, x, y, TEXT_COLOR, true);
  }
}
