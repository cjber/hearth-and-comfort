package dev.cjber.hearthcomfort;

import dev.cjber.hearthcomfort.client.ClientComfortState;
import dev.cjber.hearthcomfort.comfort.ComfortCommand;
import dev.cjber.hearthcomfort.comfort.ComfortScanner;
import dev.cjber.hearthcomfort.config.HearthComfortConfig;
import dev.cjber.hearthcomfort.effect.RestedEffect;
import dev.cjber.hearthcomfort.server.ComfortTracker;
import java.util.function.Supplier;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(HearthComfort.MOD_ID)
public final class Loader {
  private static final DeferredRegister<Block> BLOCKS =
      DeferredRegister.create(Registries.BLOCK, HearthComfort.MOD_ID);
  private static final DeferredRegister<Item> ITEMS =
      DeferredRegister.create(Registries.ITEM, HearthComfort.MOD_ID);
  private static final DeferredRegister<MobEffect> EFFECTS =
      DeferredRegister.create(Registries.MOB_EFFECT, HearthComfort.MOD_ID);
  private static final HearthComfortConfig CONFIG =
      HearthComfortConfig.load(FMLPaths.CONFIGDIR.get());
  private static final Supplier<Block> HEARTH =
      BLOCKS.register("hearth", () -> HearthComfort.hearth(CONFIG));
  private static final Supplier<Item> HEARTH_ITEM =
      ITEMS.register("hearth", () -> new BlockItem(HEARTH.get(), new Item.Properties()));
  private static final Supplier<Item> MUG =
      ITEMS.register("cocoa_mug", () -> HearthComfort.mug(CONFIG));
  private static final DeferredHolder<MobEffect, RestedEffect> RESTED =
      EFFECTS.register(
          "rested",
          () -> new RestedEffect(CONFIG.regenIntervalTicks, CONFIG.speedBonus, CONFIG.regenAmount));

  public Loader(IEventBus bus) {
    bus.addListener(this::packets);
    var gameBus = NeoForge.EVENT_BUS;
    gameBus.addListener(
        (ServerTickEvent.Post event) -> ComfortTracker.onEndTick(event.getServer()));

    BLOCKS.register(bus);
    ITEMS.register(bus);
    EFFECTS.register(bus);
    bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
      if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(HEARTH_ITEM.get());
      if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) event.accept(MUG.get());
    });
    ComfortTracker.register(CONFIG);
    gameBus.addListener(
        (RegisterCommandsEvent event) -> ComfortCommand.register(event.getDispatcher(), CONFIG));
    gameBus.addListener((TagsUpdatedEvent event) -> {
      if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD)
        ComfortScanner.reload(event.getRegistryAccess());
    });
    gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent event) ->
        ComfortTracker.disconnect(event.getEntity().getUUID()));
  }

  private void packets(RegisterPayloadHandlersEvent event) {
    event
        .registrar("1")
        .playToClient(
            ComfortPayload.TYPE,
            ComfortPayload.CODEC,
            (message, context) ->
                ClientComfortState.update(
                    message.comfort(), message.atHome(), message.restSecondsLeft()));
  }

  static void send(ServerPlayer player, ComfortPayload payload) {
    PacketDistributor.sendToPlayer(player, payload);
  }

  static FoodProperties cocoaFood() {
    return new FoodProperties.Builder()
        .nutrition(4)
        .saturationModifier(0.6F)
        .alwaysEdible()
        .build();
  }

  public static ResourceLocation id(String path) {
    return ResourceLocation.fromNamespaceAndPath(HearthComfort.MOD_ID, path);
  }

  static Holder<MobEffect> rested() {
    return RESTED;
  }

  static AdvancementHolder advancement(MinecraftServer server, String name) {
    return server.getAdvancements().get(id(name));
  }
}
