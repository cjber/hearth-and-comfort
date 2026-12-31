package dev.cjber.hearthcomfort.gametest;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

@Mod("hearthcomfort_test")
public final class TestMod {
  public TestMod(net.neoforged.bus.api.IEventBus bus) {
    bus.addListener((RegisterGameTestsEvent event) -> event.register(LoaderTests.class));
  }
}
