package dev.cjber.hearthcomfort.server;

import dev.cjber.hearthcomfort.comfort.ComfortResult;
import dev.cjber.hearthcomfort.comfort.ComfortScanner;
import dev.cjber.hearthcomfort.config.HearthComfortConfig;
import dev.cjber.hearthcomfort.logic.ComfortMath;
import dev.cjber.hearthcomfort.net.ComfortPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public final class ComfortTracker {
  private static final int SCAN_INTERVAL_TICKS = 20;
  private static final Map<UUID, PlayerState> STATES = new HashMap<>();
  private static HearthComfortConfig config;
  private static Holder<MobEffect> restedEffect;
  private static int restTicksNeeded;

  private ComfortTracker() {}

  public static void register(HearthComfortConfig config, Holder<MobEffect> restedEffect) {
    ComfortTracker.config = config;
    ComfortTracker.restedEffect = restedEffect;
    restTicksNeeded = ComfortMath.restTicks(config.restSeconds);

    PayloadTypeRegistry.clientboundPlay().register(ComfortPayload.TYPE, ComfortPayload.CODEC);
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> STATES.remove(handler.player.getUUID()));
    ServerTickEvents.END_SERVER_TICK.register(ComfortTracker::onEndTick);
  }

  private static void onEndTick(MinecraftServer server) {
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
      if (state.atHome) {
        state.restTicks++;
        if (state.restTicks >= restTicksNeeded) {
          state.restTicks = 0;
          grantRested(player, state.comfort);
        }
      } else {
        state.restTicks = 0;
      }
      trackSleep(player, state);
    }
  }

  private static void trackSleep(ServerPlayer player, PlayerState state) {
    ServerLevel level = player.level();
    if (player.isSleeping()) {
      if (!state.wasSleeping) {
        state.wasSleeping = true;
        state.sleepStartGameTime = level.getGameTime();
        state.sleepStartDayTime = level.getOverworldClockTime();
      }
      return;
    }
    if (!state.wasSleeping) {
      return;
    }
    state.wasSleeping = false;
    long gameTimeElapsed = level.getGameTime() - state.sleepStartGameTime;
    long dayTimeElapsed = level.getOverworldClockTime() - state.sleepStartDayTime;
    if (ComfortMath.nightSkipped(gameTimeElapsed, dayTimeElapsed)) {
      grantRested(player, state.comfort);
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
    boolean changed = result.comfort() != state.comfort || result.atHome() != state.atHome;
    state.comfort = result.comfort();
    state.atHome = result.atHome();
    state.lastScanTick = now;
    if (sendAlways || changed) {
      ServerPlayNetworking.send(player, new ComfortPayload(state.comfort, state.atHome));
    }
  }

  private static void grantRested(ServerPlayer player, int comfort) {
    int duration =
        ComfortMath.restedDurationTicks(
            config.baseDurationSeconds, config.secondsPerComfort, comfort);
    player.addEffect(new MobEffectInstance(restedEffect, duration, 0));
  }

  private static final class PlayerState {
    int comfort;
    boolean atHome;
    int restTicks;
    long lastScanTick;
    int scanPhase;
    boolean wasSleeping;
    long sleepStartGameTime;
    long sleepStartDayTime;

    PlayerState(long tick) {
      this.lastScanTick = tick;
    }
  }
}
