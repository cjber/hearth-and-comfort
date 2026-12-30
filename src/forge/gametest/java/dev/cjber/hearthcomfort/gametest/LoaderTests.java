package dev.cjber.hearthcomfort.gametest;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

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

  static ServerPlayer player(GameTestHelper helper) {
    // Forge disables advancements for FakePlayer. Use a real inventory listener without logging in.
    var level = helper.getLevel();
    var player =
        new ServerPlayer(
            level.getServer(), level, new GameProfile(UUID.randomUUID(), "HearthTest"));
    player.connection =
        new ServerGamePacketListenerImpl(
            level.getServer(), new Connection(PacketFlow.SERVERBOUND), player);
    player.initInventoryMenu();
    return player;
  }

  static void release(ServerPlayer player) {
    player.getAdvancements().stopListening();
  }

  static boolean handled(GameTestHelper helper, ServerPlayer player, BlockHitResult hit) {
    var level = helper.getLevel();
    var state = level.getBlockState(hit.getBlockPos());
    return state.use(level, player, InteractionHand.MAIN_HAND, hit).consumesAction();
  }

  static void checkInterval(GameTestHelper helper, ServerPlayer player, MobEffect effect) {
    helper.assertTrue(
        effect.isDurationEffectTick(50, 0) && !effect.isDurationEffectTick(49, 0), "heal interval");
    effect.applyEffectTick(player, 0);
  }
}
