package dev.cjber.hearthcomfort;

import dev.cjber.hearthcomfort.block.ModBlocks;
import dev.cjber.hearthcomfort.comfort.ComfortCommand;
import dev.cjber.hearthcomfort.comfort.ComfortScanner;
import dev.cjber.hearthcomfort.config.HearthComfortConfig;
import dev.cjber.hearthcomfort.effect.ModEffects;
import dev.cjber.hearthcomfort.net.ComfortPayload;
import dev.cjber.hearthcomfort.server.ComfortTracker;
import java.util.stream.Stream;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;

public final class HearthComfort implements ModInitializer {
  public static final String MOD_ID = "hearthcomfort";

  public static final TagKey<Block> HEAT_SOURCES =
      TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, "heat_sources"));
  private static Holder<MobEffect> rested;

  @Override
  public void onInitialize() {
    HearthComfortConfig config =
        HearthComfortConfig.load(FabricLoader.getInstance().getConfigDir());
    rested = ModEffects.register(config);
    ModBlocks.register(config);
    ComfortTracker.register(config);
    CommonLifecycleEvents.TAGS_LOADED.register((access, sync) -> ComfortScanner.reload(access));
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, access, environment) -> ComfortCommand.register(dispatcher, config));
    PayloadTypeRegistry.clientboundPlay().register(ComfortPayload.TYPE, ComfortPayload.CODEC);
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> ComfortTracker.disconnect(handler.player.getUUID()));
    ServerTickEvents.END_SERVER_TICK.register(ComfortTracker::onEndTick);
  }

  public static Stream<TagKey<Block>> blockTags(RegistryAccess access) {
    return access.lookupOrThrow(Registries.BLOCK).getTags().map(HolderSet.Named::key);
  }

  public static long dayTime(ServerPlayer player) {
    return player.level().getOverworldClockTime();
  }

  public static MobEffectInstance rested(LivingEntity player) {
    return player.getEffect(rested);
  }

  public static MobEffectInstance restedInstance(int duration) {
    return new MobEffectInstance(rested, duration, 0);
  }

  public static void send(ServerPlayer player, int score, boolean home, int seconds) {
    ServerPlayNetworking.send(player, new ComfortPayload(score, home, seconds));
  }

  public static void overlay(Player player, Component text) {
    player.sendOverlayMessage(text);
  }

  public static void award(
      ServerPlayer player, MinecraftServer server, String name, String criterion) {
    var advancement = server.getAdvancements().get(Identifier.fromNamespaceAndPath(MOD_ID, name));
    if (advancement != null) player.getAdvancements().award(advancement, criterion);
  }
}
