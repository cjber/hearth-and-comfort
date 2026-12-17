package dev.cjber.hearthcomfort.gametest.compat;

import net.minecraft.client.Minecraft;

public final class Chat {
  private Chat() {}

  /** Empties the chat history; 26.4 keeps the chat on the Hud. */
  public static void clear(Minecraft mc) {
    mc.gui.hud.getChat().clearMessages(false);
  }
}
