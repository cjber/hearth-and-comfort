package dev.cjber.hearthcomfort.effect;

import dev.cjber.hearthcomfort.HearthComfort;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

final class RestedEffect extends MobEffect {
  private final int regenIntervalTicks;
  private final double regenAmount;

  RestedEffect(int regenIntervalTicks, double speedBonus, double regenAmount) {
    super(MobEffectCategory.BENEFICIAL, 0xF2A65A);
    this.regenIntervalTicks = regenIntervalTicks;
    this.regenAmount = regenAmount;
    addAttributeModifier(
        Attributes.MOVEMENT_SPEED,
        Identifier.fromNamespaceAndPath(HearthComfort.MOD_ID, "rested"),
        speedBonus,
        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
  }

  @Override
  public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
    return regenIntervalTicks > 0 && regenAmount > 0.0 && tickCount % regenIntervalTicks == 0;
  }

  @Override
  public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplification) {
    if (regenAmount > 0.0 && mob.getHealth() < mob.getMaxHealth()) {
      mob.heal((float) regenAmount);
    }
    return true;
  }
}
