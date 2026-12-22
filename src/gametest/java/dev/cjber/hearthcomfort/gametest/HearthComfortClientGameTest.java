package dev.cjber.hearthcomfort.gametest;

import dev.cjber.hearthcomfort.block.HearthBlock;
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
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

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
            .adjustSettings(settings -> {
              // Consistent settings select the flat preset; use a normal world for real terrain.
              Holder<WorldPreset> normal =
                  settings
                      .getSettings()
                      .worldgenLoadContext()
                      .lookupOrThrow(Registries.WORLD_PRESET)
                      .getOrThrow(WorldPresets.NORMAL);
              settings.setWorldType(new WorldCreationUiState.WorldTypeEntry(normal));
              settings.setSeed("hearthcomfort");
            })
            .create()) {
      TestServerContext server = world.getServer();
      Singleplayer.waitForChunksRender(world);
      BlockPos roomCenter =
          server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().blockPosition());
      server.runCommand("gamemode survival @a");
      server.runCommand("difficulty peaceful");
      server.runCommand("time set 13000");
      server.runCommand("weather clear");
      server.runCommand("gamerule advance_time false");
      server.runCommand("gamerule advance_weather false");
      server.runCommand("gamerule natural_health_regeneration false");
      server.runCommand("gamerule show_advancement_messages false");
      server.computeOnServer(s -> {
        s.getGameRules().set(GameRules.RANDOM_TICK_SPEED, 0, s);
        s.getGameRules().set(GameRules.BLOCK_DROPS, false, s);
        return 0;
      });
      buildRoom(server);
      server.runCommand("kill @e[type=item]");

      server.runCommand("execute as @p at @s run tp @s ~ ~ ~-12 facing ~ ~2 ~");
      Singleplayer.waitForChunksRender(world);
      context.waitTicks(40);
      if (ClientComfortState.atHome()) {
        throw new AssertionError("player outside the room counts as at home");
      }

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
      assertAdvancementDone(server, "root");
      assertAdvancementDone(server, "at_home");
      assertAdvancementDone(server, "cozy");
      assertAdvancementDone(server, "furnished");
      // Let the advancement toasts clear so the resting HUD is the focus of the shot.
      context.waitTicks(20 * 14);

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
      // Let the toast queue and overlay message clear before the inventory shot.
      context.waitTicks(20 * 15);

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

      hearthScenes(context, server, roomCenter);
      mugScene(context, server, rested, roomCenter);
      compareTiers(context, world, server, roomCenter);
      sleepThroughTheNight(context, server, roomCenter);
    }
  }

  /** Feeds the hearth logs, lights it with flint and steel and shoots it from two angles. */
  private static void hearthScenes(
      ClientGameTestContext context, TestServerContext server, BlockPos roomCenter) {
    BlockPos hearth = roomCenter.offset(0, 0, 4);
    server.runCommand(
        "setblock "
            + hearth.getX()
            + " "
            + hearth.getY()
            + " "
            + hearth.getZ()
            + " hearthcomfort:hearth[facing=north,lit=false,logs=0]");
    stand(server, roomCenter, -2.0, 1.0, hearth);
    context.waitTicks(10);
    server.computeOnServer(s -> {
      ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
      for (int i = 0; i < 4; i++) {
        useOnHearth(player, hearth, new ItemStack(Items.OAK_LOG));
      }
      var state = player.level().getBlockState(hearth);
      state.useWithoutItem(player.level(), player, hit(hearth));
      return 0;
    });
    context.waitTicks(20);
    server.computeOnServer(s -> {
      ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
      useOnHearth(player, hearth, new ItemStack(Items.FLINT_AND_STEEL));
      return 0;
    });
    boolean lit =
        server.computeOnServer(s -> s.overworld().getBlockState(hearth).getValue(HearthBlock.LIT));
    if (!lit) {
      throw new AssertionError("flint and steel did not light the hearth");
    }
    context.waitTicks(20 * 3);
    stand(server, roomCenter, -2.5, 0.5, hearth);
    context.waitTicks(20);
    shot(context, "hearthcomfort-10-fire-a");
    stand(server, roomCenter, 2.5, 0.5, hearth);
    context.waitTicks(20);
    shot(context, "hearthcomfort-11-fire-b");
  }

  /** Drinks a Mug of Cocoa at home: Rested at once, then longer Rested with a second mug. */
  private static void mugScene(
      ClientGameTestContext context,
      TestServerContext server,
      Holder<MobEffect> rested,
      BlockPos roomCenter) {
    BlockPos hearth = roomCenter.offset(0, 0, 4);
    stand(server, roomCenter, -2.0, 1.0, hearth);
    server.runCommand("effect clear @p hearthcomfort:rested");
    server.runCommand("clear @p");
    server.runCommand("give @p hearthcomfort:cocoa_mug 2");
    context.waitTicks(60);
    context.runOnClient(mc -> mc.player.getInventory().setSelectedSlot(0));
    context.getInput().holdKey(o -> o.keyUse);
    context.waitTicks(16);
    shot(context, "hearthcomfort-12-mug");
    context.waitFor(mc -> mc.player != null && mc.player.hasEffect(rested), 60);
    context.getInput().releaseKey(o -> o.keyUse);
    int first = restedTicks(server, rested);
    context.waitTicks(10);
    context.getInput().holdKey(o -> o.keyUse);
    context.waitTicks(50);
    context.getInput().releaseKey(o -> o.keyUse);
    int second = restedTicks(server, rested);
    if (second < first + 3000) {
      throw new AssertionError(
          "a second mug should add three minutes, got " + first + " then " + second);
    }
  }

  private static int restedTicks(TestServerContext server, Holder<MobEffect> rested) {
    return server.computeOnServer(s -> {
      var instance = s.getPlayerList().getPlayers().getFirst().getEffect(rested);
      return instance == null ? 0 : instance.getDuration();
    });
  }

  private static BlockHitResult hit(BlockPos pos) {
    return new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
  }

  private static void useOnHearth(ServerPlayer player, BlockPos pos, ItemStack stack) {
    player
        .level()
        .getBlockState(pos)
        .useItemOn(stack, player.level(), player, InteractionHand.MAIN_HAND, hit(pos));
  }

  /**
   * Stands the player {@code dx} east and {@code dz} south of the room centre, facing the hearth.
   */
  private static void stand(
      TestServerContext server, BlockPos roomCenter, double dx, double dz, BlockPos hearth) {
    server.runCommand(
        "execute as @p run tp @s "
            + (roomCenter.getX() + dx + 0.5)
            + " "
            + roomCenter.getY()
            + " "
            + (roomCenter.getZ() + dz + 0.5)
            + " facing "
            + (hearth.getX() + 0.5)
            + " "
            + (hearth.getY() + 0.5)
            + " "
            + (hearth.getZ() + 0.5));
  }

  /** A bare hut scores low and /comfort names what is missing; the furnished room scores 13. */
  private static void compareTiers(
      ClientGameTestContext context,
      TestSingleplayerContext world,
      TestServerContext server,
      BlockPos roomCenter) {
    BlockPos bareView = roomCenter.offset(40, 0, 0);
    server.runCommand("effect clear @p hearthcomfort:rested");
    server.runCommand("time set noon");
    // The player can fall while chunks load, so anchor the hut to bareView.
    teleport(server, bareView.getX(), bareView.getY(), bareView.getZ(), 8, 0.5);
    Singleplayer.waitForChunksRender(world);
    String[] hut = {
      "fill ~-3 ~-1 ~-3 ~3 ~4 ~3 air",
      "fill ~-3 ~-1 ~-3 ~3 ~3 ~3 spruce_planks hollow",
      "fill ~-3 ~1 ~-1 ~-3 ~2 ~1 glass",
      "setblock ~ ~ ~2 campfire",
      "setblock ~-2 ~ ~1 red_bed[facing=south,part=foot]",
      "setblock ~-2 ~ ~2 red_bed[facing=south,part=head]",
    };
    String hutOrigin =
        "execute positioned "
            + bareView.getX()
            + " "
            + bareView.getY()
            + " "
            + (bareView.getZ() + 2)
            + " run ";
    for (String command : hut) {
      server.runCommand(hutOrigin + command);
    }
    server.runCommand("kill @e[type=item]");
    teleport(server, bareView.getX(), bareView.getY(), bareView.getZ(), 8, -2.0);
    Singleplayer.waitForChunksRender(world);
    context.waitTicks(60);
    int bare = ClientComfortState.comfort();
    if (!ClientComfortState.atHome() || bare <= 0 || bare >= ComfortMath.COZY_COMFORT) {
      throw new AssertionError("expected a bare hut to be at home with low comfort, got " + bare);
    }
    typeComfortCommand(context);
    shot(context, "hearthcomfort-7-bare");

    teleport(server, roomCenter.getX(), roomCenter.getY(), roomCenter.getZ() - 2, 6, 0.3);
    Singleplayer.waitForChunksRender(world);
    server.runCommand("time set 13000");
    context.waitTicks(60);
    if (ClientComfortState.comfort() != ComfortMath.FULL_COMFORT) {
      throw new AssertionError(
          "expected the furnished room to score "
              + ComfortMath.FULL_COMFORT
              + " again, got "
              + ClientComfortState.comfort());
    }
    typeComfortCommand(context);
    shot(context, "hearthcomfort-8-furnished-a");
    BlockPos hearth = roomCenter.offset(0, 0, 4);
    stand(server, roomCenter, 2.2, -2.5, hearth);
    context.waitTicks(20);
    shot(context, "hearthcomfort-8-furnished-b");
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
    server.runCommand("time set 12600");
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
      "fill ~-5 ~-1 ~-5 ~5 ~5 ~5 air",
      "fill ~-5 ~-1 ~-5 ~5 ~-1 ~5 birch_planks",
      "fill ~-5 ~ ~-5 ~5 ~4 ~-5 spruce_planks",
      "fill ~-5 ~ ~5 ~5 ~4 ~5 spruce_planks",
      "fill ~-5 ~ ~-4 ~-5 ~4 ~4 spruce_planks",
      "fill ~5 ~ ~-4 ~5 ~4 ~4 spruce_planks",
      "fill ~-5 ~5 ~-5 ~5 ~5 ~5 spruce_planks",
      "fill ~-3 ~1 ~-5 ~-2 ~2 ~-5 glass",
      "fill ~2 ~1 ~-5 ~3 ~2 ~-5 glass",
      "fill ~-3 ~1 ~5 ~-2 ~2 ~5 glass",
      "fill ~2 ~1 ~5 ~3 ~2 ~5 glass",
      "fill ~5 ~1 ~-2 ~5 ~2 ~-1 glass",
      "fill ~5 ~1 ~2 ~5 ~2 ~3 glass",
      "fill ~-5 ~1 ~-2 ~-5 ~2 ~-1 glass",
      "fill ~-5 ~1 ~2 ~-5 ~2 ~3 glass",
      "fill ~-5 ~ ~-5 ~-5 ~4 ~-5 stripped_spruce_log",
      "fill ~5 ~ ~-5 ~5 ~4 ~-5 stripped_spruce_log",
      "fill ~-5 ~ ~5 ~-5 ~4 ~5 stripped_spruce_log",
      "fill ~5 ~ ~5 ~5 ~4 ~5 stripped_spruce_log",
      "fill ~-1 ~ ~4 ~1 ~1 ~4 stone_bricks",
      "setblock ~ ~ ~4 hearthcomfort:hearth[facing=north,lit=true,logs=4]",
      "fill ~ ~1 ~4 ~ ~4 ~4 stone_bricks",
      "setblock ~-1 ~2 ~4 stone_brick_slab[type=bottom]",
      "setblock ~1 ~2 ~4 stone_brick_slab[type=bottom]",
      "setblock ~-3 ~ ~3 red_bed[facing=south,part=foot]",
      "setblock ~-3 ~ ~4 red_bed[facing=south,part=head]",
      "setblock ~-2 ~ ~4 lantern",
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
