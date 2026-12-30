package dev.cjber.hearthcomfort.gametest;

import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.fml.common.Mod;

@Mod("hearthcomfort_test")
public final class TestMod {
  @SuppressWarnings("removal")
  public TestMod() {
    var bus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
    bus.addListener((RegisterGameTestsEvent event) -> event.register(LoaderTests.class));
  }
}
