package dev.cjber.hearthcomfort.client;

import dev.cjber.hearthcomfort.HearthComfort;
import dev.cjber.hearthcomfort.client.compat.Hud;
import dev.cjber.hearthcomfort.net.ComfortPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

public final class HearthComfortClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ClientPlayNetworking.registerGlobalReceiver(
        ComfortPayload.TYPE,
        (payload, context) ->
            ClientComfortState.update(
                payload.comfort(), payload.atHome(), payload.restSecondsLeft()));
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientComfortState.reset());
    HudElementRegistry.attachElementAfter(
        VanillaHudElements.HOTBAR,
        Identifier.fromNamespaceAndPath(HearthComfort.MOD_ID, "comfort"),
        Hud.element(new ComfortHud()::draw));
  }
}
