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

  RestedEffect(int regenIntervalTicks, double speedBonus) {
    super(MobEffectCategory.BENEFICIAL, 0xF2A65A);
    this.regenIntervalTicks = regenIntervalTicks;
    addAttributeModifier(
        Attributes.MOVEMENT_SPEED,
        Identifier.fromNamespaceAndPath(HearthComfort.MOD_ID, "rested"),
        speedBonus,
        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
  }

  @Override
  public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
    return regenIntervalTicks > 0 && tickCount % regenIntervalTicks == 0;
  }

  @Override
  public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplification) {
    if (mob.getHealth() < mob.getMaxHealth()) {
      mob.heal(1.0F);
    }
    return true;
  }
}
