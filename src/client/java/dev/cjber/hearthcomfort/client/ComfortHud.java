package dev.cjber.hearthcomfort.client;

import dev.cjber.hearthcomfort.HearthComfort;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;

/** Shows comfort, rest progress and the Rested timer beside the hotbar while at home. */
final class ComfortHud implements HudElement {
  private static final Identifier RESTED_ID =
      Identifier.fromNamespaceAndPath(HearthComfort.MOD_ID, "rested");
  private static final int TEXT_COLOR = 0xFFFFFFFF;

  @Override
  public void extractRenderState(GuiGraphicsExtractor graphics) {
    if (!ClientComfortState.atHome()) {
      return;
    }

    Minecraft minecraft = Minecraft.getInstance();
    Font font = minecraft.font;
    int y = graphics.guiHeight() - 22 + 7;
    drawLine(
        graphics,
        font,
        Component.translatable("hud.hearthcomfort.comfort", ClientComfortState.comfort()),
        y);

    MobEffectInstance rested = restedInstance(minecraft.player);
    if (rested != null) {
      int seconds = (rested.getDuration() + 19) / 20;
      String time = String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
      drawLine(graphics, font, Component.translatable("hud.hearthcomfort.rested", time), y - 10);
    } else if (ClientComfortState.restSecondsLeft() > 0) {
      drawLine(
          graphics,
          font,
          Component.translatable("hud.hearthcomfort.resting", ClientComfortState.restSecondsLeft()),
          y - 10);
    }
  }

  private static void drawLine(GuiGraphicsExtractor graphics, Font font, Component text, int y) {
    int textWidth = font.width(text);
    int x = graphics.guiWidth() / 2 + 91 + 30 + 4;
    if (x + textWidth > graphics.guiWidth() - 2) {
      x = graphics.guiWidth() - textWidth - 2;
    }
    graphics.text(font, text, x, y, TEXT_COLOR, true);
  }

  private static MobEffectInstance restedInstance(LocalPlayer player) {
    if (player == null) {
      return null;
    }
    return BuiltInRegistries.MOB_EFFECT.get(RESTED_ID).map(player::getEffect).orElse(null);
  }
}
