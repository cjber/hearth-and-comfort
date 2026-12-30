package dev.cjber.hearthcomfort.client;

import dev.cjber.hearthcomfort.HearthComfort;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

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
    return MobEffectUtil.formatDuration(effect, 1.0F);
  }
}
