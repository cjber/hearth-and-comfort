package dev.cjber.hearthcomfort.gametest;

import dev.cjber.hearthcomfort.HearthComfort;
import dev.cjber.hearthcomfort.Loader;
import dev.cjber.hearthcomfort.block.HearthBlock;
import dev.cjber.hearthcomfort.comfort.ComfortCommand;
import dev.cjber.hearthcomfort.comfort.ComfortScanner;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

final class Scenarios {
  private static final BlockPos CENTER = new BlockPos(8, 2, 8);
  private static final BlockPos FIRE = CENTER.south(2);
  private static final BlockPos ROOF = CENTER.above(3);
  private final GameTestHelper helper;

  Scenarios(GameTestHelper helper) {
    this.helper = helper;
  }

  @SuppressWarnings("removal")
  private void withPlayer(Consumer<ServerPlayer> test) {
    ServerPlayer p = helper.makeMockServerPlayerInLevel();
    try {
      BlockPos center = helper.absolutePos(CENTER);
      p.setPos(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
      for (int i = 2; i <= 10; i++) helper.setBlock(CENTER.above(i), Blocks.AIR);
      test.accept(p);
    } finally {
      helper.getLevel().getServer().getPlayerList().remove(p);
    }
    helper.succeed();
  }

  void room() {
    withPlayer(player -> {
      helper.setBlock(ROOF, Blocks.DARK_OAK_PLANKS);
      helper.setBlock(FIRE, Blocks.CAMPFIRE);
      helper.setBlock(CENTER.offset(-2, 0, 2), Blocks.RED_BED);
      helper.setBlock(CENTER.offset(-2, 0, 3), Blocks.RED_BED);
      helper.setBlock(CENTER.east(2), Blocks.OAK_STAIRS);
      helper.setBlock(CENTER.offset(2, 0, 2), Blocks.CRAFTING_TABLE);
      helper.setBlock(CENTER.offset(-1, 0, -1), Blocks.RED_CARPET);
      helper.setBlock(CENTER.offset(-3, 1, 0), Blocks.RED_BANNER);
      helper.setBlock(CENTER.offset(-2, 0, -2), Blocks.POTTED_RED_TULIP);
      helper.setBlock(CENTER.offset(2, 1, -2), Blocks.BOOKSHELF);
      helper.setBlock(CENTER.offset(-1, 2, 0), Blocks.LANTERN);
      helper.setBlock(CENTER.offset(-3, 2, 0), Blocks.GLASS);
      helper.setBlock(CENTER.offset(1, 0, 1), Blocks.CHEST);
      var full = ComfortScanner.scan(player, 8);
      helper.assertTrue(full.atHome() && full.comfort() == 12, "eleven kinds and a roof: " + full);
      helper.setBlock(
          FIRE, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false));
      var dark = ComfortScanner.scan(player, 8);
      helper.assertTrue(!dark.atHome() && dark.comfort() == 11, "unlit campfire: " + dark);
      helper.setBlock(FIRE, Blocks.CAMPFIRE);
      helper.setBlock(ROOF, Blocks.AIR);
      var open = ComfortScanner.scan(player, 8);
      helper.assertTrue(!open.atHome() && open.comfort() == 11, "missing roof: " + open);
    });
  }

  void command() {
    withPlayer(player -> {
      helper.setBlock(ROOF, Blocks.DARK_OAK_PLANKS);
      helper.setBlock(FIRE, Blocks.CAMPFIRE);
      helper.setBlock(CENTER.east(2), Blocks.CRAFTING_TABLE);
      var room = ComfortScanner.scan(player, 8);
      var lines = ComfortCommand.report(room);
      helper.assertTrue(
          room.found().contains("fire")
              && room.found().contains("table")
              && room.missing().contains("bed"),
          "found and missing: " + room);
      helper.assertTrue(
          lines.size() == 5
              && lines.get(0).getString().equals("Comfort here: " + room.comfort() + " of 13")
              && lines.get(4).getString().contains("bed"),
          "comfort report: " + lines);
    });
  }

  void rested() {
    withPlayer(player -> {
      player.setHealth(10);
      double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
      player.addEffect(HearthComfort.restedInstance(50));
      helper.assertTrue(
          Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed * 1.1) < 1e-6,
          "Rested grants ten percent speed");
      var effect = HearthComfort.rested(player).getEffect();
      LoaderTests.checkInterval(helper, player, effect);
      helper.assertTrue(player.getHealth() == 11, "Rested heals one point");
    });
  }

  void recipes() {
    withPlayer(player -> {
      var book = player.getRecipeBook();
      helper.assertFalse(
          book.contains(Loader.id("hearth")) || book.contains(Loader.id("cocoa_mug")),
          "both recipes start unknown");
      player.getInventory().add(new ItemStack(Items.CAMPFIRE));
      player.inventoryMenu.broadcastChanges();
      helper.assertTrue(
          book.contains(Loader.id("hearth")) && !book.contains(Loader.id("cocoa_mug")),
          "campfire unlocks only the hearth");
      player.getInventory().add(new ItemStack(Items.COCOA_BEANS));
      player.inventoryMenu.broadcastChanges();
      helper.assertTrue(book.contains(Loader.id("cocoa_mug")), "beans unlock cocoa");
    });
  }

  private HearthBlock hearth() {
    return (HearthBlock)
        helper
            .getLevel()
            .registryAccess()
            .registryOrThrow(Registries.BLOCK)
            .get(Loader.id("hearth"));
  }

  private boolean use(ServerPlayer player, ItemStack stack) {
    var pos = helper.absolutePos(FIRE);
    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    return LoaderTests.handled(
        helper, player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
  }

  void fuel() {
    withPlayer(player -> {
      helper.setBlock(ROOF, Blocks.STONE);
      helper.setBlock(FIRE, hearth());
      var flint = new ItemStack(Items.FLINT_AND_STEEL);
      use(player, flint);
      helper.assertFalse(
          helper.getBlockState(FIRE).getValue(HearthBlock.LIT), "empty hearth stays dark");
      var logs = new ItemStack(Items.OAK_LOG, 6);
      for (int i = 0; i < 6; i++) use(player, logs);
      helper.assertTrue(
          helper.getBlockState(FIRE).getValue(HearthBlock.LOGS) == 4, "four log capacity");
      helper.assertFalse(ComfortScanner.scan(player, 8).heated(), "unlit hearth gives no heat");
      use(player, flint);
      var room = ComfortScanner.scan(player, 8);
      helper.assertTrue(
          room.atHome() && room.found().contains("fire") && room.found().contains("hearth"),
          "lit hearth warms room: " + room);
      helper.assertTrue(
          helper.getBlockState(FIRE).getLightEmission(helper.getLevel(), helper.absolutePos(FIRE))
              == 15,
          "full light");
    });
  }

  void passThrough() {
    withPlayer(player -> {
      helper.setBlock(FIRE, hearth());
      helper.assertFalse(use(player, new ItemStack(Items.TORCH)), "torches pass through");
      helper.assertFalse(
          use(
              player,
              new ItemStack(
                  helper
                      .getLevel()
                      .registryAccess()
                      .registryOrThrow(Registries.ITEM)
                      .get(Loader.id("cocoa_mug")))),
          "cocoa can be drunk");
      helper.assertTrue(use(player, ItemStack.EMPTY), "empty hand reads the hearth");
    });
  }

  void burn() {
    helper.setBlock(
        FIRE,
        hearth().defaultBlockState().setValue(HearthBlock.LOGS, 2).setValue(HearthBlock.LIT, true));
    var level = helper.getLevel();
    for (int logs = 1; logs >= 0; logs--) {
      helper.getBlockState(FIRE).tick(level, helper.absolutePos(FIRE), level.getRandom());
      var state = helper.getBlockState(FIRE);
      helper.assertTrue(
          state.getValue(HearthBlock.LOGS) == logs && state.getValue(HearthBlock.LIT) == (logs > 0),
          "one log per burn tick: " + state);
    }
    helper.succeed();
  }
}
