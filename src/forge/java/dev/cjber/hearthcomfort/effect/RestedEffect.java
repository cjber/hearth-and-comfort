package dev.cjber.hearthcomfort.effect;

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
        "f89c63ae-bf9b-4d0c-8d67-6a700ceede88",
        speedBonus,
        AttributeModifier.Operation.MULTIPLY_TOTAL);
  }

  @Override
  public boolean isDurationEffectTick(int tickCount, int amplification) {
    return regenIntervalTicks > 0 && regenAmount > 0.0 && tickCount % regenIntervalTicks == 0;
  }

  @Override
  public void applyEffectTick(LivingEntity mob, int amplification) {
    if (regenAmount > 0.0 && mob.getHealth() < mob.getMaxHealth()) {
      mob.heal((float) regenAmount);
    }
  }
}
