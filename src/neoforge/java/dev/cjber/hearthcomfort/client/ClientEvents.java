package dev.cjber.hearthcomfort.client;

import dev.cjber.hearthcomfort.HearthComfort;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = HearthComfort.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
  private ClientEvents() {}

  @SubscribeEvent
  public static void render(RenderGuiEvent.Post event) {
    ComfortHud.draw(event.getGuiGraphics());
  }

  @SubscribeEvent
  public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
    ClientComfortState.reset();
  }

  static Component duration(MobEffectInstance effect) {
    return MobEffectUtil.formatDuration(
        effect,
        1.0F,
        net.minecraft.client.Minecraft.getInstance().level.tickRateManager().tickrate());
  }
}
