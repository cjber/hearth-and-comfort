package dev.cjber.hearthcomfort.client;

import dev.cjber.hearthcomfort.HearthComfort;
import dev.cjber.hearthcomfort.logic.HudPosition;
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
    Component comfort =
        Component.translatable("hud.hearthcomfort.comfort", ClientComfortState.comfort());
    MobEffectInstance rested = HearthComfort.rested(minecraft.player);
    Component timer = null;
    if (rested != null) {
      Component time = ClientEvents.duration(rested);
      timer = Component.translatable("hud.hearthcomfort.rested", time);
    } else if (ClientComfortState.restSecondsLeft() > 0) {
      timer =
          Component.translatable("hud.hearthcomfort.resting", ClientComfortState.restSecondsLeft());
    }
    HudPosition pos =
        HudPosition.place(
            graphics.guiWidth(),
            graphics.guiHeight(),
            font.width(comfort),
            timer == null ? 0 : font.width(timer));
    graphics.drawString(font, comfort, pos.x(), pos.y(), TEXT_COLOR, true);
    if (timer != null) {
      graphics.drawString(font, timer, pos.x(), pos.y() - 10, TEXT_COLOR, true);
    }
  }
}
