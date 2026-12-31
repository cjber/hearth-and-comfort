package dev.cjber.hearthcomfort;

import dev.cjber.hearthcomfort.block.HearthBlock;
import dev.cjber.hearthcomfort.config.HearthComfortConfig;
import dev.cjber.hearthcomfort.item.CocoaMugItem;
import java.util.stream.Stream;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class HearthComfort {
  public static final String MOD_ID = "hearthcomfort";
  public static final TagKey<Block> HEAT_SOURCES =
      TagKey.create(Registries.BLOCK, Loader.id("heat_sources"));

  private HearthComfort() {}

  public static Stream<TagKey<Block>> blockTags(RegistryAccess access) {
    return access.registryOrThrow(Registries.BLOCK).getTagNames();
  }

  public static long dayTime(ServerPlayer player) {
    return player.level().getDayTime();
  }

  public static MobEffectInstance rested(LivingEntity player) {
    return player.getEffect(Loader.rested());
  }

  public static MobEffectInstance restedInstance(int ticks) {
    return new MobEffectInstance(Loader.rested(), ticks, 0);
  }

  public static void send(ServerPlayer player, int score, boolean home, int seconds) {
    Loader.send(player, new ComfortPayload(score, home, seconds));
  }

  public static void overlay(Player player, Component text) {
    player.displayClientMessage(text, true);
  }

  public static void award(
      ServerPlayer player, MinecraftServer server, String name, String criterion) {
    var advancement = Loader.advancement(server, name);
    if (advancement != null) player.getAdvancements().award(advancement, criterion);
  }

  static HearthBlock hearth(HearthComfortConfig config) {
    return new HearthBlock(
        BlockBehaviour.Properties.of()
            .sound(SoundType.STONE)
            .mapColor(MapColor.STONE)
            .strength(3.5F)
            .requiresCorrectToolForDrops()
            .lightLevel(state -> state.getValue(HearthBlock.LIT) ? 15 : 0),
        config.hearthLogSeconds * 20);
  }

  static Item mug(HearthComfortConfig config) {
    return new CocoaMugItem(
        new Item.Properties().stacksTo(16).food(Loader.cocoaFood()), config.mugBonusSeconds) {
      @Override
      public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
      }
    };
  }
}
