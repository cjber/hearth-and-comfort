package dev.cjber.hearthcomfort.gametest;

import dev.cjber.hearthcomfort.block.HearthBlock;
import dev.cjber.hearthcomfort.comfort.ComfortCommand;
import dev.cjber.hearthcomfort.comfort.ComfortResult;
import dev.cjber.hearthcomfort.comfort.ComfortScanner;
import dev.cjber.hearthcomfort.gametest.compat.MockPlayer;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Headless server checks for comfort scanning and the Rested effect. */
public final class HearthComfortGameTest {
  private static final Identifier RESTED_ID =
      Identifier.fromNamespaceAndPath("hearthcomfort", "rested");

  @GameTest(maxTicks = 100)
  public void comfortScoreAndAtHome(GameTestHelper helper) {
    ServerPlayer player = MockPlayer.survival(helper);
    BlockPos center = helper.absolutePos(new BlockPos(4, 2, 4));
    player.setPos(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);

    buildFullRoom(helper);
    ComfortResult full = ComfortScanner.scan(player, 8);
    helper.assertTrue(
        full.atHome(), "a roofed room with a lit campfire counts as at home, got " + full);
    helper.assertTrue(
        full.comfort() == 12,
        "every decoration kind but the hearth plus a roof gives comfort 12, got " + full.comfort());

    helper.setBlock(
        new BlockPos(4, 2, 6),
        Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false));
    ComfortResult dark = ComfortScanner.scan(player, 8);
    helper.assertFalse(dark.atHome(), "an unlit campfire is not a heat source");
    helper.assertTrue(
        dark.comfort() == 11, "an unlit fire loses its comfort point, got " + dark.comfort());

    helper.setBlock(new BlockPos(4, 2, 6), Blocks.CAMPFIRE.defaultBlockState());
    helper.setBlock(new BlockPos(4, 5, 4), Blocks.AIR);
    helper.assertTrue(
        helper.getBlockState(new BlockPos(4, 5, 4)).isAir(),
        "the roof block is removed, got " + helper.getBlockState(new BlockPos(4, 5, 4)));
    ComfortResult open = ComfortScanner.scan(player, 8);
    helper.assertFalse(
        open.atHome(),
        "standing without a roof is not at home, player at "
            + player.getEyePosition()
            + " above "
            + helper.getBlockState(new BlockPos(4, 4, 4)));
    helper.assertTrue(
        open.comfort() == 11, "a missing roof loses its comfort point, got " + open.comfort());
    helper.succeed();
  }

  @GameTest(maxTicks = 100)
  public void commandNamesWhatIsFoundAndMissing(GameTestHelper helper) {
    ServerPlayer player = MockPlayer.survival(helper);
    BlockPos center = helper.absolutePos(new BlockPos(4, 2, 4));
    player.setPos(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
    for (int y = 4; y <= 12; y++) {
      helper.setBlock(new BlockPos(4, y, 4), Blocks.AIR);
    }
    helper.setBlock(new BlockPos(4, 5, 4), Blocks.DARK_OAK_PLANKS);
    helper.setBlock(new BlockPos(4, 2, 6), Blocks.CAMPFIRE);
    helper.setBlock(new BlockPos(6, 2, 6), Blocks.CRAFTING_TABLE);

    ComfortResult bare = ComfortScanner.scan(player, 8);
    helper.assertTrue(
        bare.found().contains("fire") && bare.found().contains("table"),
        "the campfire and crafting table are named as found, got " + bare.found());
    helper.assertFalse(bare.found().contains("bed"), "no bed was placed, got " + bare.found());
    helper.assertTrue(
        bare.missing().contains("bed") && bare.missing().contains("storage"),
        "the bed and storage kinds are named as missing, got " + bare.missing());
    helper.assertTrue(
        bare.comfort() == bare.found().size() + 1,
        "comfort is the found kinds plus the roof, got " + bare);
    helper.assertTrue(bare.sheltered() && bare.heated(), "roof and lit fire are reported");

    List<Component> lines = ComfortCommand.report(bare);
    helper.assertTrue(lines.size() == 5, "the report has five lines, got " + lines);
    helper.assertTrue(
        lines.get(0).getString().equals("Comfort here: " + bare.comfort() + " of 13"),
        "the first line gives the score out of 13, got " + lines.get(0).getString());
    helper.assertTrue(
        lines.get(4).getString().contains("bed"),
        "the missing line names the bed, got " + lines.get(4).getString());
    helper.succeed();
  }

  @GameTest(maxTicks = 100)
  public void restedEffectHealsAndSpeedsUp(GameTestHelper helper) {
    ServerPlayer player = MockPlayer.survival(helper);
    BlockPos center = helper.absolutePos(new BlockPos(4, 2, 4));
    player.setPos(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
    Holder<MobEffect> rested = BuiltInRegistries.MOB_EFFECT.get(RESTED_ID).orElseThrow();
    MobEffect effect = rested.value();

    helper.assertTrue(effect.shouldApplyEffectTickThisTick(50, 0), "Rested heals every 50 ticks");
    helper.assertFalse(effect.shouldApplyEffectTickThisTick(49, 0), "Rested waits between heals");

    player.setHealth(10.0F);
    effect.applyEffectTick(helper.getLevel(), player, 0);
    helper.assertTrue(
        Math.abs(player.getHealth() - 11.0F) < 1e-4F,
        "Rested heals 1 health point each tick it applies, got " + player.getHealth());

    double baseSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
    java.util.Map<Holder<net.minecraft.world.entity.ai.attributes.Attribute>, AttributeModifier>
        modifiers = new java.util.HashMap<>();
    effect.createModifiers(0, modifiers::put);
    AttributeModifier speedModifier = modifiers.get(Attributes.MOVEMENT_SPEED);
    helper.assertTrue(speedModifier != null, "Rested adds a movement speed modifier");
    helper.assertTrue(
        Math.abs(speedModifier.amount() - 0.10) < 1e-9
            && speedModifier.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
        "Rested adds 10% total movement speed, got " + speedModifier);
    helper.assertTrue(baseSpeed > 0.0, "mock player has a base movement speed");
    helper.succeed();
  }

  @GameTest(maxTicks = 100)
  @SuppressWarnings("removal")
  public void recipesUnlockFromIngredients(GameTestHelper helper) {
    // Joining the level installs the inventory listener that fires recipe advancements.
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    try {
      helper.assertFalse(knowsRecipe(player, "hearth"), "the Hearth recipe starts unknown");
      helper.assertFalse(knowsRecipe(player, "cocoa_mug"), "the cocoa mug recipe starts unknown");

      player.getInventory().add(new ItemStack(Items.CAMPFIRE));
      player.inventoryMenu.broadcastChanges();
      helper.assertTrue(
          knowsRecipe(player, "hearth"), "holding a campfire unlocks the Hearth recipe");
      helper.assertFalse(
          knowsRecipe(player, "cocoa_mug"), "a campfire does not unlock the cocoa mug recipe");

      player.getInventory().add(new ItemStack(Items.COCOA_BEANS));
      player.inventoryMenu.broadcastChanges();
      helper.assertTrue(knowsRecipe(player, "hearth"), "the Hearth recipe stays known");
      helper.assertTrue(
          knowsRecipe(player, "cocoa_mug"), "holding cocoa beans unlocks the cocoa mug recipe");
    } finally {
      helper.getLevel().getServer().getPlayerList().remove(player);
    }
    helper.succeed();
  }

  @GameTest(maxTicks = 100)
  public void hearthTakesLogsLightsAndCounts(GameTestHelper helper) {
    ServerPlayer player = MockPlayer.survival(helper);
    BlockPos center = helper.absolutePos(new BlockPos(4, 2, 4));
    player.setPos(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
    for (int y = 4; y <= 12; y++) {
      helper.setBlock(new BlockPos(4, y, 4), Blocks.AIR);
    }
    helper.setBlock(new BlockPos(4, 5, 4), Blocks.DARK_OAK_PLANKS);
    BlockPos hearthPos = new BlockPos(4, 2, 6);
    helper.setBlock(hearthPos, hearth());
    BlockPos abs = helper.absolutePos(hearthPos);

    ItemStack flint = new ItemStack(Items.FLINT_AND_STEEL);
    use(helper, player, abs, flint);
    helper.assertTrue(
        !helper.getBlockState(hearthPos).getValue(HearthBlock.LIT),
        "a hearth with no logs will not light");

    ItemStack logs = new ItemStack(Items.OAK_LOG, 6);
    for (int i = 0; i < 6; i++) {
      use(helper, player, abs, logs);
    }
    helper.assertTrue(
        helper.getBlockState(hearthPos).getValue(HearthBlock.LOGS) == HearthBlock.MAX_LOGS,
        "a hearth holds four logs");

    ComfortResult unlit = ComfortScanner.scan(player, 8);
    helper.assertFalse(unlit.heated(), "a hearth that is not lit gives no heat");
    helper.assertFalse(unlit.found().contains("hearth"), "an unlit hearth is not counted");

    use(helper, player, abs, flint);
    helper.assertTrue(
        helper.getBlockState(hearthPos).getValue(HearthBlock.LIT), "flint and steel lights it");
    helper.assertTrue(
        helper.getBlockState(hearthPos).getLightEmission() == 15, "a lit hearth gives full light");
    ComfortResult lit = ComfortScanner.scan(player, 8);
    helper.assertTrue(lit.atHome(), "a lit hearth under a roof is home, got " + lit);
    helper.assertTrue(
        lit.found().contains("hearth") && lit.found().contains("fire"),
        "a lit hearth counts as both a hearth and a fire, got " + lit.found());
    helper.succeed();
  }

  @GameTest(maxTicks = 100)
  public void hearthBurnsOneLogAtATime(GameTestHelper helper) {
    BlockPos pos = new BlockPos(2, 2, 2);
    helper.setBlock(
        pos,
        hearth().defaultBlockState().setValue(HearthBlock.LIT, true).setValue(HearthBlock.LOGS, 2));
    BlockPos abs = helper.absolutePos(pos);
    tick(helper, abs);
    helper.assertTrue(
        helper.getBlockState(pos).getValue(HearthBlock.LOGS) == 1
            && helper.getBlockState(pos).getValue(HearthBlock.LIT),
        "a burn step uses one log and keeps burning, got " + helper.getBlockState(pos));
    tick(helper, abs);
    helper.assertTrue(
        helper.getBlockState(pos).getValue(HearthBlock.LOGS) == 0
            && !helper.getBlockState(pos).getValue(HearthBlock.LIT),
        "the last log goes out, got " + helper.getBlockState(pos));
    helper.succeed();
  }

  @GameTest(maxTicks = 100)
  public void hearthLeavesOtherItemsAlone(GameTestHelper helper) {
    ServerPlayer player = MockPlayer.survival(helper);
    BlockPos pos = new BlockPos(2, 2, 2);
    helper.setBlock(pos, hearth());
    BlockPos abs = helper.absolutePos(pos);

    for (ItemStack other : new ItemStack[] {new ItemStack(Items.TORCH), new ItemStack(cocoa())}) {
      helper.assertTrue(
          use(helper, player, abs, other) == InteractionResult.PASS,
          "a hearth passes " + other + " through to be used as normal");
    }
    helper.assertTrue(
        use(helper, player, abs, ItemStack.EMPTY) == InteractionResult.TRY_WITH_EMPTY_HAND,
        "an empty hand reads the hearth");
    helper.succeed();
  }

  private static boolean knowsRecipe(ServerPlayer player, String path) {
    return player
        .getRecipeBook()
        .contains(
            ResourceKey.create(
                Registries.RECIPE, Identifier.fromNamespaceAndPath("hearthcomfort", path)));
  }

  private static Item cocoa() {
    return BuiltInRegistries.ITEM.getValue(
        Identifier.fromNamespaceAndPath("hearthcomfort", "cocoa_mug"));
  }

  private static Block hearth() {
    return BuiltInRegistries.BLOCK.getValue(
        Identifier.fromNamespaceAndPath("hearthcomfort", "hearth"));
  }

  private static InteractionResult use(
      GameTestHelper helper, ServerPlayer player, BlockPos abs, ItemStack stack) {
    BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.NORTH, abs, false);
    return helper
        .getLevel()
        .getBlockState(abs)
        .useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
  }

  private static void tick(GameTestHelper helper, BlockPos abs) {
    helper
        .getLevel()
        .getBlockState(abs)
        .tick(helper.getLevel(), abs, helper.getLevel().getRandom());
  }

  /** Looked up by name because the colour variants are fields on 26.1.2 and helpers on 26.4. */
  private static Block block(String name) {
    return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name));
  }

  /** One block of every default decoration tag, a lit campfire and a roof over the player. */
  private static void buildFullRoom(GameTestHelper helper) {
    for (int y = 4; y <= 12; y++) {
      helper.setBlock(new BlockPos(4, y, 4), Blocks.AIR);
    }
    helper.setBlock(new BlockPos(4, 5, 4), Blocks.DARK_OAK_PLANKS);
    helper.setBlock(new BlockPos(4, 2, 6), Blocks.CAMPFIRE);
    helper.setBlock(new BlockPos(2, 2, 6), block("red_bed"));
    helper.setBlock(new BlockPos(2, 2, 7), block("red_bed"));
    helper.setBlock(new BlockPos(6, 2, 4), Blocks.OAK_STAIRS);
    helper.setBlock(new BlockPos(6, 2, 6), Blocks.CRAFTING_TABLE);
    helper.setBlock(new BlockPos(3, 2, 3), block("red_carpet"));
    helper.setBlock(new BlockPos(1, 3, 4), block("red_banner"));
    helper.setBlock(new BlockPos(2, 2, 2), Blocks.POTTED_RED_TULIP);
    helper.setBlock(new BlockPos(6, 3, 2), Blocks.BOOKSHELF);
    helper.setBlock(new BlockPos(3, 4, 4), Blocks.LANTERN);
    helper.setBlock(new BlockPos(1, 4, 4), Blocks.GLASS);
    helper.setBlock(new BlockPos(5, 2, 5), Blocks.CHEST);
  }
}
