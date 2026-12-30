package dev.cjber.hearthcomfort.effect;

import dev.cjber.hearthcomfort.Loader;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class RestedEffect extends MobEffect {
  private final int regenIntervalTicks;
  private final double regenAmount;

  public RestedEffect(int regenIntervalTicks, double speedBonus, double regenAmount) {
    super(MobEffectCategory.BENEFICIAL, 0xF2A65A);
    this.regenIntervalTicks = regenIntervalTicks;
    this.regenAmount = regenAmount;
    addAttributeModifier(
        Attributes.MOVEMENT_SPEED,
        Loader.id("rested"),
        speedBonus,
        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
  }

  @Override
  public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
    return regenIntervalTicks > 0 && regenAmount > 0.0 && tickCount % regenIntervalTicks == 0;
  }

  @Override
  public boolean applyEffectTick(LivingEntity mob, int amplification) {
    if (regenAmount > 0.0 && mob.getHealth() < mob.getMaxHealth()) {
      mob.heal((float) regenAmount);
    }
    return true;
  }
}
