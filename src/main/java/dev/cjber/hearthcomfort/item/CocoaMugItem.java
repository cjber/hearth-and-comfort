package dev.cjber.hearthcomfort.item;

import dev.cjber.hearthcomfort.server.ComfortTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A hot drink: drunk at home it gives Rested at once, or lengthens Rested you already have. */
public final class CocoaMugItem extends Item {
  private final int bonusSeconds;

  public CocoaMugItem(Properties properties, int bonusSeconds) {
    super(properties);
    this.bonusSeconds = bonusSeconds;
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
    ItemStack result = super.finishUsingItem(stack, level, entity);
    if (entity instanceof ServerPlayer player) {
      ComfortTracker.drinkAtHome(player, bonusSeconds);
    }
    return result;
  }
}
