package dev.cjber.hearthcomfort.server;

import dev.cjber.hearthcomfort.HearthComfort;
import dev.cjber.hearthcomfort.comfort.ComfortResult;
import dev.cjber.hearthcomfort.comfort.ComfortScanner;
import dev.cjber.hearthcomfort.config.HearthComfortConfig;
import dev.cjber.hearthcomfort.logic.ComfortMath;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;

public final class ComfortTracker {
  private static final int SCAN_INTERVAL_TICKS = 20;
  private static final String ADVANCEMENT_CRITERION = "unlocked";
  private static final Map<UUID, PlayerState> STATES = new HashMap<>();
  private static HearthComfortConfig config;
  private static int restTicksNeeded;

  private ComfortTracker() {}

  public static void register(HearthComfortConfig config) {
    ComfortTracker.config = config;
    restTicksNeeded = ComfortMath.restTicks(config.restSeconds);
  }

  public static void disconnect(UUID id) {
    STATES.remove(id);
  }

  public static void onEndTick(MinecraftServer server) {
    long now = server.getTickCount();
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      PlayerState state = STATES.get(player.getUUID());
      if (state == null) {
        state = newState(player, now);
        STATES.put(player.getUUID(), state);
        refresh(player, state, now, true);
      } else if (now % SCAN_INTERVAL_TICKS == state.scanPhase
          && now - state.lastScanTick >= SCAN_INTERVAL_TICKS) {
        refresh(player, state, now, false);
      }
      if (state.atHome && !player.isSleeping() && HearthComfort.rested(player) == null) {
        state.restTicks++;
        if (state.restTicks >= restTicksNeeded) {
          state.restTicks = 0;
          grantRested(player, state.comfort);
          send(player, state, 0);
        }
      } else {
        state.restTicks = 0;
      }
      trackSleep(player, state);
    }
  }

  private static void trackSleep(ServerPlayer player, PlayerState state) {
    var level = player.level();
    if (player.isSleeping()) {
      if (!state.wasSleeping) {
        state.wasSleeping = true;
        state.sleepStartGameTime = level.getGameTime();
        state.sleepStartDayTime = HearthComfort.dayTime(player);
        state.sleepComfort = ComfortScanner.scan(player, config.comfortRadius).comfort();
      }
      return;
    }
    if (!state.wasSleeping) {
      return;
    }
    state.wasSleeping = false;
    long gameTimeElapsed = level.getGameTime() - state.sleepStartGameTime;
    long dayTimeElapsed = HearthComfort.dayTime(player) - state.sleepStartDayTime;
    if (config.grantRestedOnSleep && ComfortMath.nightSkipped(gameTimeElapsed, dayTimeElapsed)) {
      grantRested(player, state.sleepComfort);
    }
  }

  private static PlayerState newState(ServerPlayer player, long tick) {
    PlayerState state = new PlayerState(tick);
    state.scanPhase = ComfortMath.scanPhase(player.getUUID().hashCode(), SCAN_INTERVAL_TICKS);
    return state;
  }

  private static void refresh(
      ServerPlayer player, PlayerState state, long now, boolean sendAlways) {
    ComfortResult result = ComfortScanner.scan(player, config.comfortRadius);
    boolean resting =
        result.atHome() && HearthComfort.rested(player) == null && !player.isSleeping();
    int restSecondsLeft = resting ? currentRestSeconds(state) : 0;
    boolean changed =
        result.comfort() != state.comfort
            || result.atHome() != state.atHome
            || restSecondsLeft != state.sentRestSeconds;
    state.comfort = result.comfort();
    state.atHome = result.atHome();
    state.lastScanTick = now;
    if (state.atHome) {
      award(player, "at_home");
    }
    if (state.comfort >= ComfortMath.COZY_COMFORT) {
      award(player, "cozy");
    }
    if (state.comfort >= ComfortMath.FULL_COMFORT) {
      award(player, "furnished");
    }
    if (sendAlways || changed) {
      send(player, state, restSecondsLeft);
    }
  }

  private static int currentRestSeconds(PlayerState state) {
    return ComfortMath.restSecondsLeft(restTicksNeeded, state.restTicks);
  }

  private static void send(ServerPlayer player, PlayerState state, int restSecondsLeft) {
    state.sentRestSeconds = restSecondsLeft;
    HearthComfort.send(player, state.comfort, state.atHome, restSecondsLeft);
  }

  /**
   * A hot drink at home: grants Rested at once, or lengthens the Rested the player has. Away from
   * home it does nothing beyond the food.
   */
  public static void drinkAtHome(ServerPlayer player, int bonusSeconds) {
    PlayerState state = STATES.get(player.getUUID());
    if (state == null || !state.atHome) {
      return;
    }
    MobEffectInstance current = HearthComfort.rested(player);
    if (current == null) {
      state.restTicks = 0;
      grantRested(player, state.comfort);
      send(player, state, 0);
    } else {
      player.addEffect(HearthComfort.restedInstance(current.getDuration() + bonusSeconds * 20));
    }
  }

  private static void grantRested(ServerPlayer player, int comfort) {
    int duration =
        ComfortMath.restedDurationTicks(
            config.baseDurationSeconds, config.secondsPerComfort, comfort);
    if (duration <= 0) {
      return;
    }
    player.addEffect(HearthComfort.restedInstance(duration));
    HearthComfort.overlay(player, Component.translatable("message.hearthcomfort.rested"));
    player
        .level()
        .playSound(
            null,
            player.blockPosition(),
            SoundEvents.PLAYER_LEVELUP,
            SoundSource.PLAYERS,
            0.4F,
            1.5F);
    award(player, "rested");
  }

  private static void award(ServerPlayer player, String name) {
    MinecraftServer server = player.level().getServer();
    if (server == null) {
      return;
    }
    HearthComfort.award(player, server, name, ADVANCEMENT_CRITERION);
    // The tab's root is earned with the first advancement under it.
    if (!name.equals("root")) {
      award(player, "root");
    }
  }

  private static final class PlayerState {
    int comfort;
    boolean atHome;
    int restTicks;
    int sentRestSeconds;
    long lastScanTick;
    int scanPhase;
    boolean wasSleeping;
    int sleepComfort;
    long sleepStartGameTime;
    long sleepStartDayTime;

    PlayerState(long tick) {
      this.lastScanTick = tick;
    }
  }
}
