package dev.cjber.hearthcomfort.effect;

import dev.cjber.hearthcomfort.HearthComfort;
import dev.cjber.hearthcomfort.config.HearthComfortConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
  private ModEffects() {}

  public static Holder<MobEffect> register(HearthComfortConfig config) {
    return Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT,
        Identifier.fromNamespaceAndPath(HearthComfort.MOD_ID, "rested"),
        new RestedEffect(config.regenIntervalTicks, config.speedBonus, config.regenAmount));
  }
}
