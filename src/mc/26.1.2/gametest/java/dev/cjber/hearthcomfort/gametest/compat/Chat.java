package dev.cjber.hearthcomfort.gametest.compat;

import net.minecraft.client.Minecraft;

public final class Chat {
  private Chat() {}

  /** Empties the chat history; 26.1.2 keeps the chat on the Gui. */
  public static void clear(Minecraft mc) {
    mc.gui.getChat().clearMessages(false);
  }
}
