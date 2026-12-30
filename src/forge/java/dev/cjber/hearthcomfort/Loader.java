package dev.cjber.hearthcomfort;

import dev.cjber.hearthcomfort.client.ClientComfortState;
import dev.cjber.hearthcomfort.comfort.ComfortCommand;
import dev.cjber.hearthcomfort.comfort.ComfortScanner;
import dev.cjber.hearthcomfort.config.HearthComfortConfig;
import dev.cjber.hearthcomfort.effect.RestedEffect;
import dev.cjber.hearthcomfort.server.ComfortTracker;
import java.util.function.Supplier;
import net.minecraft.advancements.Advancement;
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
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;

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
  private static final Supplier<MobEffect> RESTED =
      EFFECTS.register(
          "rested",
          () -> new RestedEffect(CONFIG.regenIntervalTicks, CONFIG.speedBonus, CONFIG.regenAmount));

  private static final String VERSION = "1";
  private static final SimpleChannel CHANNEL =
      NetworkRegistry.newSimpleChannel(
          id("comfort"), () -> VERSION, VERSION::equals, VERSION::equals);

  @SuppressWarnings("removal")
  public Loader() {
    var bus = FMLJavaModLoadingContext.get().getModEventBus();
    CHANNEL
        .messageBuilder(ComfortPayload.class, 0, NetworkDirection.PLAY_TO_CLIENT)
        .encoder(ComfortPayload::write)
        .decoder(ComfortPayload::read)
        .consumerMainThread((message, context) ->
            ClientComfortState.update(
                message.comfort(), message.atHome(), message.restSecondsLeft()))
        .add();
    var gameBus = MinecraftForge.EVENT_BUS;
    gameBus.addListener((TickEvent.ServerTickEvent event) -> {
      if (event.phase == TickEvent.Phase.END) ComfortTracker.onEndTick(event.getServer());
    });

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

  static void send(ServerPlayer player, ComfortPayload payload) {
    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
  }

  static FoodProperties cocoaFood() {
    return new FoodProperties.Builder().nutrition(4).saturationMod(0.6F).alwaysEat().build();
  }

  public static ResourceLocation id(String path) {
    return ResourceLocation.fromNamespaceAndPath(HearthComfort.MOD_ID, path);
  }

  static MobEffect rested() {
    return RESTED.get();
  }

  static Advancement advancement(MinecraftServer server, String name) {
    return server.getAdvancements().getAdvancement(id(name));
  }
}
