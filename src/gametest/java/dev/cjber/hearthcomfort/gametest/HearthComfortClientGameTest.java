package dev.cjber.hearthcomfort.gametest;

import dev.cjber.hearthcomfort.client.ClientComfortState;
import dev.cjber.hearthcomfort.gametest.compat.Chat;
import dev.cjber.hearthcomfort.gametest.compat.Singleplayer;
import dev.cjber.hearthcomfort.logic.ComfortMath;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Builds a decorated, roofed room with windows and storage, stands the player in it and checks the
 * comfort score, the resting HUD, advancements, the Rested effect and sleeping through the night.
 * Takes a screenshot at each visual step.
 */
@SuppressWarnings("UnstableApiUsage")
public class HearthComfortClientGameTest implements FabricClientGameTest {
  private static final Identifier RESTED =
      Identifier.fromNamespaceAndPath("hearthcomfort", "rested");

  @Override
  public void runTest(ClientGameTestContext context) {
    context.runOnClient(mc -> mc.options.guiScale().set(4));
    context.waitTicks(2);
    try (TestSingleplayerContext world =
        context
            .worldBuilder()
            .adjustSettings(settings -> settings.setSeed("hearthcomfort"))
            .create()) {
      TestServerContext server = world.getServer();
      Singleplayer.waitForChunksRender(world);
      BlockPos roomCenter =
          server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().blockPosition());
      server.runCommand("gamemode survival @a");
      server.runCommand("difficulty peaceful");
      server.runCommand("time set noon");
      server.runCommand("weather clear");
      server.runCommand("gamerule advance_time false");
      server.runCommand("gamerule advance_weather false");
      server.runCommand("gamerule natural_health_regeneration false");
      server.runCommand("gamerule show_advancement_messages false");
      buildRoom(server);

      server.runCommand("execute as @p at @s run tp @s ~ ~ ~-12 facing ~ ~2 ~");
      Singleplayer.waitForChunksRender(world);
      context.waitTicks(40);
      if (ClientComfortState.atHome()) {
        throw new AssertionError("player outside the room counts as at home");
      }
      shot(context, "hearthcomfort-1-outside");

      server.runCommand("execute as @p at @s run tp @s ~ ~ ~10 facing ~ ~0.3 ~16");
      Singleplayer.waitForChunksRender(world);
      context.waitTicks(60);
      if (!ClientComfortState.atHome()
          || ClientComfortState.comfort() != ComfortMath.FULL_COMFORT) {
        throw new AssertionError(
            "expected at home with comfort "
                + ComfortMath.FULL_COMFORT
                + ", got atHome="
                + ClientComfortState.atHome()
                + " comfort="
                + ClientComfortState.comfort());
      }
      if (ClientComfortState.restSecondsLeft() <= 0 || ClientComfortState.restSecondsLeft() > 20) {
        throw new AssertionError(
            "expected a resting countdown after entering the room, got "
                + ClientComfortState.restSecondsLeft());
      }
      assertAdvancementDone(server, "at_home");
      assertAdvancementDone(server, "cozy");
      assertAdvancementDone(server, "furnished");
      // Let the advancement toasts clear so the resting HUD is the focus of the shot.
      context.waitTicks(20 * 14);
      shot(context, "hearthcomfort-2-resting");

      Holder<MobEffect> rested = BuiltInRegistries.MOB_EFFECT.get(RESTED).orElseThrow();
      context.waitFor(mc -> mc.player != null && mc.player.hasEffect(rested), 20 * 25);
      context.waitTicks(20);
      if (ClientComfortState.restSecondsLeft() != 0) {
        throw new AssertionError(
            "resting countdown should stop once Rested is granted, got "
                + ClientComfortState.restSecondsLeft());
      }
      assertAdvancementDone(server, "rested");
      int restedDuration =
          server.computeOnServer(s -> {
            ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
            var instance = player.getEffect(rested);
            return instance == null ? 0 : instance.getDuration();
          });
      int minimum = ComfortMath.restedDurationTicks(480, 60, ComfortMath.FULL_COMFORT) - 200;
      if (restedDuration < minimum) {
        throw new AssertionError(
            "expected Rested to last about " + minimum + " ticks or more, got " + restedDuration);
      }
      double speed =
          context.computeOnClient(mc -> mc.player.getAttributeValue(Attributes.MOVEMENT_SPEED));
      if (speed < 0.105) {
        throw new AssertionError("expected Rested to add 10% speed, got " + speed);
      }
      // The Well Rested advancement toast is on screen and the overlay message is still fading in.
      shot(context, "hearthcomfort-3-toast");
      // Let the toast queue and overlay message clear so the Rested HUD is the focus of the shot.
      context.waitTicks(20 * 15);
      shot(context, "hearthcomfort-4-rested");

      server.computeOnServer(s -> {
        s.getPlayerList().getPlayers().getFirst().setHealth(10.0F);
        return 0;
      });
      context.waitTicks(60);
      float health =
          server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getHealth());
      if (health <= 10.5F) {
        throw new AssertionError("Rested did not regenerate health, got " + health);
      }

      context.waitTicks(60);
      LocalPlayer player = context.computeOnClient(mc -> mc.player);
      context.setScreen(() -> new InventoryScreen(player));
      context.waitTicks(10);
      shot(context, "hearthcomfort-5-inventory");
      context.setScreen(() -> null);

      compareTiers(context, world, server, roomCenter);
      sleepThroughTheNight(context, server, roomCenter);
    }
  }

  /** A bare hut scores low and /comfort names what is missing; the furnished room scores 12. */
  private static void compareTiers(
      ClientGameTestContext context,
      TestSingleplayerContext world,
      TestServerContext server,
      BlockPos roomCenter) {
    server.runCommand("effect clear @p hearthcomfort:rested");
    server.runCommand("time set noon");
    teleport(server, roomCenter.getX() + 40, roomCenter.getY(), roomCenter.getZ(), 8, 0.5);
    Singleplayer.waitForChunksRender(world);
    String[] hut = {
      "fill ~-3 ~-1 ~-3 ~3 ~4 ~3 air",
      "fill ~-3 ~-1 ~-3 ~3 ~3 ~3 spruce_planks hollow",
      "fill ~-3 ~ ~-1 ~-3 ~2 ~1 air",
      "setblock ~ ~ ~2 campfire",
      "setblock ~-2 ~ ~1 red_bed[facing=south,part=foot]",
      "setblock ~-2 ~ ~2 red_bed[facing=south,part=head]",
    };
    for (String command : hut) {
      server.runCommand("execute at @p positioned ~ ~ ~2 run " + command);
    }
    context.waitTicks(60);
    int bare = ClientComfortState.comfort();
    if (!ClientComfortState.atHome() || bare <= 0 || bare >= ComfortMath.COZY_COMFORT) {
      throw new AssertionError("expected a bare hut to be at home with low comfort, got " + bare);
    }
    typeComfortCommand(context);
    shot(context, "hearthcomfort-7-bare");

    teleport(server, roomCenter.getX(), roomCenter.getY(), roomCenter.getZ() - 2, 6, 0.3);
    Singleplayer.waitForChunksRender(world);
    context.waitTicks(60);
    if (ClientComfortState.comfort() != ComfortMath.FULL_COMFORT) {
      throw new AssertionError(
          "expected the furnished room to score "
              + ComfortMath.FULL_COMFORT
              + " again, got "
              + ClientComfortState.comfort());
    }
    typeComfortCommand(context);
    shot(context, "hearthcomfort-8-furnished");
  }

  /** Teleports the player and faces it {@code ahead} blocks south, at the given height offset. */
  private static void teleport(
      TestServerContext server, int x, int y, int z, int ahead, double up) {
    server.runCommand(
        "execute as @p run tp @s "
            + x
            + " "
            + y
            + " "
            + z
            + " facing "
            + x
            + " "
            + (y + up)
            + " "
            + (z + ahead));
  }

  /** Sends /comfort the way a player would, so the reply shows in the chat like any other. */
  private static void typeComfortCommand(ClientGameTestContext context) {
    context.runOnClient(mc -> {
      Chat.clear(mc);
      mc.player.connection.sendCommand("comfort");
    });
    context.waitTicks(10);
  }

  private static void shot(ClientGameTestContext context, String name) {
    context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix());
  }

  private static void sleepThroughTheNight(
      ClientGameTestContext context, TestServerContext server, BlockPos roomCenter) {
    server.runCommand("effect clear @p hearthcomfort:rested");
    server.runCommand("time set 13200");
    BlockPos bedHead = roomCenter.offset(-3, 0, 4);
    server.runCommand(
        "execute as @p at @s run tp @s "
            + (roomCenter.getX() - 2.5)
            + " "
            + roomCenter.getY()
            + " "
            + (roomCenter.getZ() + 2.5));
    context.waitTicks(5);
    boolean started =
        server.computeOnServer(s -> {
          ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
          player.startSleeping(bedHead);
          return player.isSleeping();
        });
    if (!started) {
      throw new AssertionError("test player could not get into bed");
    }
    context.waitTicks(45);
    context.runOnClient(Chat::clear);
    context.waitTicks(5);
    shot(context, "hearthcomfort-6-sleeping");
    context.waitTicks(5);
    server.runCommand("time set midnight");
    server.runCommand("time add 10000");
    server.computeOnServer(s -> {
      s.getPlayerList().getPlayers().getFirst().stopSleepInBed(true, true);
      return 0;
    });
    context.waitTicks(5);
    boolean restedAfterSleep =
        server.computeOnServer(s ->
            s.getPlayerList()
                .getPlayers()
                .getFirst()
                .hasEffect(BuiltInRegistries.MOB_EFFECT.get(RESTED).orElseThrow()));
    if (!restedAfterSleep) {
      throw new AssertionError("sleeping through the night did not grant Rested");
    }
  }

  private static void assertAdvancementDone(TestServerContext server, String name) {
    Identifier id = Identifier.fromNamespaceAndPath("hearthcomfort", name);
    boolean done =
        server.computeOnServer(s -> {
          var holder = s.getAdvancements().get(id);
          if (holder == null) {
            return false;
          }
          ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
          return player.getAdvancements().getOrStartProgress(holder).isDone();
        });
    if (!done) {
      throw new AssertionError("advancement " + id + " was not granted");
    }
  }

  /** A timber house with windows over the lower walls, furniture and storage inside. */
  private static void buildRoom(TestServerContext server) {
    String[] commands = {
      "fill ~-5 ~-1 ~-5 ~5 ~5 ~5 glass hollow",
      "fill ~-5 ~5 ~-5 ~5 ~5 ~5 spruce_planks",
      "fill ~-5 ~-1 ~-5 ~5 ~-1 ~5 birch_planks",
      "fill ~-5 ~ ~-5 ~5 ~1 ~-5 oak_planks",
      "fill ~-5 ~ ~5 ~5 ~1 ~5 oak_planks",
      "fill ~-5 ~ ~-4 ~-5 ~1 ~4 oak_planks",
      "fill ~5 ~ ~-4 ~5 ~1 ~4 oak_planks",
      "fill ~-5 ~ ~-5 ~-5 ~4 ~-5 stripped_spruce_log",
      "fill ~5 ~ ~-5 ~5 ~4 ~-5 stripped_spruce_log",
      "fill ~-5 ~ ~5 ~-5 ~4 ~5 stripped_spruce_log",
      "fill ~5 ~ ~5 ~5 ~4 ~5 stripped_spruce_log",
      "setblock ~ ~ ~4 campfire",
      "setblock ~-3 ~ ~3 red_bed[facing=south,part=foot]",
      "setblock ~-3 ~ ~4 red_bed[facing=south,part=head]",
      "setblock ~2 ~ ~2 spruce_stairs[facing=north]",
      "setblock ~3 ~ ~3 crafting_table",
      "setblock ~-2 ~ ~2 potted_red_tulip",
      "fill ~-1 ~ ~1 ~1 ~ ~2 red_carpet",
      "setblock ~-4 ~ ~1 bookshelf",
      "setblock ~-4 ~1 ~1 bookshelf",
      "setblock ~4 ~1 ~4 red_wall_banner[facing=north]",
      "setblock ~4 ~ ~1 chest[facing=north]",
      "setblock ~4 ~ ~2 barrel",
      "setblock ~ ~4 ~2 lantern[hanging=true]",
      "setblock ~-2 ~4 ~-2 lantern[hanging=true]",
      "setblock ~-4 ~4 ~-4 lantern[hanging=true]",
      "setblock ~4 ~4 ~-4 lantern[hanging=true]",
      "setblock ~-4 ~4 ~4 lantern[hanging=true]",
      "setblock ~4 ~4 ~4 lantern[hanging=true]",
    };
    for (String command : commands) {
      server.runCommand("execute at @p run " + command);
    }
  }
}
