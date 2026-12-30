package dev.cjber.hearthcomfort;

import dev.cjber.hearthcomfort.block.ModBlocks;
import dev.cjber.hearthcomfort.comfort.ComfortCommand;
import dev.cjber.hearthcomfort.comfort.ComfortScanner;
import dev.cjber.hearthcomfort.config.HearthComfortConfig;
import dev.cjber.hearthcomfort.effect.ModEffects;
import dev.cjber.hearthcomfort.server.ComfortTracker;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

public final class HearthComfort implements ModInitializer {
  public static final String MOD_ID = "hearthcomfort";

  @Override
  public void onInitialize() {
    HearthComfortConfig config =
        HearthComfortConfig.load(FabricLoader.getInstance().getConfigDir());
    Holder<MobEffect> rested = ModEffects.register(config);
    ModBlocks.register(config);
    ComfortScanner.register();
    ComfortCommand.register(config);
    ComfortTracker.register(config, rested);
  }
}
