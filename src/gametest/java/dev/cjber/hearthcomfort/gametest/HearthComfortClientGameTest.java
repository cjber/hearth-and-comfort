package dev.cjber.hearthcomfort.gametest;

import dev.cjber.hearthcomfort.client.ClientComfortState;
import dev.cjber.hearthcomfort.gametest.compat.Singleplayer;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/**
 * Builds a decorated, roofed room with a lit campfire, stands the player in it and checks the
 * comfort score, the HUD and the Rested effect, taking a screenshot at each step.
 */
@SuppressWarnings("UnstableApiUsage")
public class HearthComfortClientGameTest implements FabricClientGameTest {
  private static final Identifier RESTED =
      Identifier.fromNamespaceAndPath("hearthcomfort", "rested");

  @Override
  public void runTest(ClientGameTestContext context) {
    try (TestSingleplayerContext world = context.worldBuilder().create()) {
      TestServerContext server = world.getServer();
      Singleplayer.waitForChunksRender(world);
      server.runCommand("gamemode survival @a");
      server.runCommand("difficulty peaceful");
      server.runCommand("time set noon");
      server.runCommand("gamerule advance_time false");
      server.runCommand("gamerule advance_weather false");
      buildRoom(server);

      server.runCommand("execute as @p at @s run tp @s ~ ~ ~-12 facing ~ ~2 ~");
      Singleplayer.waitForChunksRender(world);
      context.waitTicks(40);
      if (ClientComfortState.atHome()) {
        throw new AssertionError("player outside the room counts as at home");
      }
      context.takeScreenshot("hearthcomfort-1-outside");

      server.runCommand("execute as @p at @s run tp @s ~ ~ ~10 facing ~ ~0.3 ~16");
      Singleplayer.waitForChunksRender(world);
      context.waitTicks(60);
      if (!ClientComfortState.atHome() || ClientComfortState.comfort() != 10) {
        throw new AssertionError(
            "expected at home with comfort 10, got atHome="
                + ClientComfortState.atHome()
                + " comfort="
                + ClientComfortState.comfort());
      }
      context.takeScreenshot("hearthcomfort-2-at-home");

      // Default rest time is 20 seconds.
      context.waitTicks(20 * 21);
      boolean rested =
          server.computeOnServer(s ->
              s.getPlayerList()
                  .getPlayers()
                  .getFirst()
                  .hasEffect(BuiltInRegistries.MOB_EFFECT.get(RESTED).orElseThrow()));
      if (!rested) {
        throw new AssertionError("player was not Rested after resting at home");
      }
      context.takeScreenshot("hearthcomfort-3-rested");

      LocalPlayer player = context.computeOnClient(mc -> mc.player);
      context.setScreen(() -> new InventoryScreen(player));
      context.waitTicks(10);
      context.takeScreenshot("hearthcomfort-4-inventory");
      context.setScreen(() -> null);
    }
  }

  /** A glass-walled room centred on the player, roofed, with one block of every category. */
  private static void buildRoom(TestServerContext server) {
    String[] commands = {
      "fill ~-5 ~-1 ~-5 ~5 ~5 ~5 glass hollow",
      "fill ~-5 ~5 ~-5 ~5 ~5 ~5 dark_oak_planks",
      "fill ~-4 ~-1 ~-4 ~4 ~-1 ~4 spruce_planks",
      "fill ~-5 ~ ~-5 ~-5 ~4 ~-5 stripped_spruce_log",
      "fill ~5 ~ ~-5 ~5 ~4 ~-5 stripped_spruce_log",
      "fill ~-5 ~ ~5 ~-5 ~4 ~5 stripped_spruce_log",
      "fill ~5 ~ ~5 ~5 ~4 ~5 stripped_spruce_log",
      "setblock ~ ~ ~4 campfire",
      "setblock ~-3 ~ ~3 red_bed[facing=south,part=foot]",
      "setblock ~-3 ~ ~4 red_bed[facing=south,part=head]",
      "setblock ~2 ~ ~2 spruce_stairs[facing=north]",
      "setblock ~3 ~ ~3 crafting_table",
      "setblock ~3 ~1 ~3 potted_red_tulip",
      "fill ~-1 ~ ~1 ~1 ~ ~2 red_carpet",
      "setblock ~-4 ~ ~1 bookshelf",
      "setblock ~-4 ~1 ~1 bookshelf",
      "setblock ~4 ~1 ~4 red_wall_banner[facing=north]",
      "setblock ~ ~4 ~2 lantern[hanging=true]",
      "setblock ~-2 ~4 ~-2 lantern[hanging=true]",
    };
    for (String command : commands) {
      server.runCommand("execute at @p run " + command);
    }
  }
}
