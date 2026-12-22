package dev.cjber.hearthcomfort.server;

import dev.cjber.hearthcomfort.HearthComfort;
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
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public final class ComfortTracker {
  private static final int SCAN_INTERVAL_TICKS = 20;
  private static final String ADVANCEMENT_CRITERION = "unlocked";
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
      if (state.atHome && !player.isSleeping() && !player.hasEffect(restedEffect)) {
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
    ServerLevel level = player.level();
    if (player.isSleeping()) {
      if (!state.wasSleeping) {
        state.wasSleeping = true;
        state.sleepStartGameTime = level.getGameTime();
        state.sleepStartDayTime = level.getOverworldClockTime();
        state.sleepComfort = ComfortScanner.scan(player, config.comfortRadius).comfort();
      }
      return;
    }
    if (!state.wasSleeping) {
      return;
    }
    state.wasSleeping = false;
    long gameTimeElapsed = level.getGameTime() - state.sleepStartGameTime;
    long dayTimeElapsed = level.getOverworldClockTime() - state.sleepStartDayTime;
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
    boolean resting = result.atHome() && !player.hasEffect(restedEffect) && !player.isSleeping();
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
    ServerPlayNetworking.send(
        player, new ComfortPayload(state.comfort, state.atHome, restSecondsLeft));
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
    MobEffectInstance current = player.getEffect(restedEffect);
    if (current == null) {
      state.restTicks = 0;
      grantRested(player, state.comfort);
      send(player, state, 0);
    } else {
      player.addEffect(
          new MobEffectInstance(restedEffect, current.getDuration() + bonusSeconds * 20, 0));
    }
  }

  private static void grantRested(ServerPlayer player, int comfort) {
    int duration =
        ComfortMath.restedDurationTicks(
            config.baseDurationSeconds, config.secondsPerComfort, comfort);
    if (duration <= 0) {
      return;
    }
    player.addEffect(new MobEffectInstance(restedEffect, duration, 0));
    player.sendOverlayMessage(Component.translatable("message.hearthcomfort.rested"));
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
    AdvancementHolder holder =
        server.getAdvancements().get(Identifier.fromNamespaceAndPath(HearthComfort.MOD_ID, name));
    if (holder != null) {
      player.getAdvancements().award(holder, ADVANCEMENT_CRITERION);
    }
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
