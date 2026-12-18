package dev.cjber.hearthcomfort.block;

import dev.cjber.hearthcomfort.HearthComfort;
import dev.cjber.hearthcomfort.compat.StoneSound;
import dev.cjber.hearthcomfort.config.HearthComfortConfig;
import dev.cjber.hearthcomfort.item.CocoaMugItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** The Hearth block and the Mug of Cocoa. */
public final class ModBlocks {
  private ModBlocks() {}

  public static void register(HearthComfortConfig config) {
    ResourceKey<Block> hearthBlockKey = key(Registries.BLOCK, "hearth");
    Block hearth =
        Registry.register(
            BuiltInRegistries.BLOCK,
            hearthBlockKey,
            new HearthBlock(
                StoneSound.apply(BlockBehaviour.Properties.of())
                    .setId(hearthBlockKey)
                    .mapColor(MapColor.STONE)
                    .strength(3.5F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(HearthBlock.LIT) ? 15 : 0),
                config.hearthLogSeconds * 20));
    ResourceKey<Item> hearthItemKey = key(Registries.ITEM, "hearth");
    Item hearthItem =
        Registry.register(
            BuiltInRegistries.ITEM,
            hearthItemKey,
            new BlockItem(
                hearth, new Item.Properties().setId(hearthItemKey).useBlockDescriptionPrefix()));

    ResourceKey<Item> mugKey = key(Registries.ITEM, "cocoa_mug");
    Item mug =
        Registry.register(
            BuiltInRegistries.ITEM,
            mugKey,
            new CocoaMugItem(
                new Item.Properties()
                    .setId(mugKey)
                    .stacksTo(16)
                    .food(
                        new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.6F)
                            .alwaysEdible()
                            .build(),
                        Consumables.DEFAULT_DRINK),
                config.mugBonusSeconds));

    CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
        .register(output -> output.accept(hearthItem));
    CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
        .register(output -> output.accept(mug));
  }

  private static <T> ResourceKey<T> key(ResourceKey<? extends Registry<T>> registry, String name) {
    return ResourceKey.create(
        registry, Identifier.fromNamespaceAndPath(HearthComfort.MOD_ID, name));
  }
}
