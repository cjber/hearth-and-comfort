package dev.cjber.hearthcomfort.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@PrefixGameTestTemplate(false)
public final class LoaderTests {
  @GameTest(template = "empty", timeoutTicks = 100)
  public void room(GameTestHelper helper) {
    new Scenarios(helper).room();
  }

  @GameTest(template = "empty", timeoutTicks = 100)
  public void command(GameTestHelper helper) {
    new Scenarios(helper).command();
  }

  @GameTest(template = "empty", timeoutTicks = 100)
  public void rested(GameTestHelper helper) {
    new Scenarios(helper).rested();
  }

  @GameTest(template = "empty", timeoutTicks = 100)
  public void recipes(GameTestHelper helper) {
    new Scenarios(helper).recipes();
  }

  @GameTest(template = "empty", timeoutTicks = 100)
  public void fuel(GameTestHelper helper) {
    new Scenarios(helper).fuel();
  }

  @GameTest(template = "empty", timeoutTicks = 100)
  public void passThrough(GameTestHelper helper) {
    new Scenarios(helper).passThrough();
  }

  @GameTest(template = "empty", timeoutTicks = 100)
  public void burn(GameTestHelper helper) {
    new Scenarios(helper).burn();
  }

  @SuppressWarnings("removal")
  static ServerPlayer player(GameTestHelper helper) {
    return helper.makeMockServerPlayerInLevel();
  }

  static void release(ServerPlayer player) {
    player.serverLevel().getServer().getPlayerList().remove(player);
  }

  static boolean handled(GameTestHelper helper, ServerPlayer player, BlockHitResult hit) {
    var level = helper.getLevel();
    var state = level.getBlockState(hit.getBlockPos());
    return state.useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit)
        != net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
  }

  static void checkInterval(
      GameTestHelper helper, ServerPlayer player, net.minecraft.core.Holder<MobEffect> holder) {
    MobEffect effect = holder.value();
    helper.assertTrue(
        effect.shouldApplyEffectTickThisTick(50, 0) && !effect.shouldApplyEffectTickThisTick(49, 0),
        "heal interval");
    effect.applyEffectTick(player, 0);
  }
}
