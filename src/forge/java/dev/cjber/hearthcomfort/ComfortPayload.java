package dev.cjber.hearthcomfort;

import net.minecraft.network.FriendlyByteBuf;

record ComfortPayload(int comfort, boolean atHome, int restSecondsLeft) {
  static ComfortPayload read(FriendlyByteBuf buffer) {
    return new ComfortPayload(buffer.readVarInt(), buffer.readBoolean(), buffer.readVarInt());
  }

  void write(FriendlyByteBuf buffer) {
    buffer.writeVarInt(comfort);
    buffer.writeBoolean(atHome);
    buffer.writeVarInt(restSecondsLeft);
  }
}
