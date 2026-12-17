package dev.cjber.hearthcomfort.net;

import dev.cjber.hearthcomfort.HearthComfort;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Server to client: the player's current comfort level, whether they stand where they could become
 * Rested (sheltered, near a lit fire), and how many seconds of resting are left.
 */
public record ComfortPayload(int comfort, boolean atHome, int restSecondsLeft)
    implements CustomPacketPayload {
  public static final Type<ComfortPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath(HearthComfort.MOD_ID, "comfort"));

  public static final StreamCodec<RegistryFriendlyByteBuf, ComfortPayload> CODEC =
      StreamCodec.composite(
          ByteBufCodecs.VAR_INT,
          ComfortPayload::comfort,
          ByteBufCodecs.BOOL,
          ComfortPayload::atHome,
          ByteBufCodecs.VAR_INT,
          ComfortPayload::restSecondsLeft,
          ComfortPayload::new);

  @Override
  public Type<ComfortPayload> type() {
    return TYPE;
  }
}
