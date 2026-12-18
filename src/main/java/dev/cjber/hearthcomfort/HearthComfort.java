package dev.cjber.hearthcomfort;

import dev.cjber.hearthcomfort.block.ModBlocks;
import dev.cjber.hearthcomfort.comfort.ComfortCommand;
import dev.cjber.hearthcomfort.comfort.ComfortScanner;
import dev.cjber.hearthcomfort.config.HearthComfortConfig;
import dev.cjber.hearthcomfort.effect.ModEffects;
import dev.cjber.hearthcomfort.server.ComfortTracker;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HearthComfort implements ModInitializer {
  public static final String MOD_ID = "hearthcomfort";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  @Override
  public void onInitialize() {
    HearthComfortConfig config = HearthComfortConfig.load();
    Holder<MobEffect> rested = ModEffects.register(config);
    ModBlocks.register(config);
    ComfortScanner.register();
    ComfortCommand.register(config);
    ComfortTracker.register(config, rested);
  }
}
