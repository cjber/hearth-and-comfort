package dev.cjber.hearthcomfort.comfort;

import dev.cjber.hearthcomfort.HearthComfort;
import dev.cjber.hearthcomfort.compat.Roof;
import dev.cjber.hearthcomfort.logic.ComfortMath;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class ComfortScanner {
  private static final String COMFORT_PREFIX = "comfort/";
  // Every hearthcomfort:comfort/* block tag; set on each tag load, which precedes any player
  // joining.
  private static List<TagKey<Block>> comfortCategories = List.of();

  private ComfortScanner() {}

  public static void reload(RegistryAccess registryAccess) {
    comfortCategories =
        HearthComfort.blockTags(registryAccess)
            .filter(tag ->
                tag.location().getNamespace().equals(HearthComfort.MOD_ID)
                    && tag.location().getPath().startsWith(COMFORT_PREFIX)
                    && tag.location().getPath().length() > COMFORT_PREFIX.length())
            .toList();
  }

  public static ComfortResult scan(ServerPlayer player, int radius) {
    var level = player.level();
    BlockPos origin = player.blockPosition();
    BlockPos head = BlockPos.containing(player.getEyePosition());
    boolean sheltered = hasRoof(level, head, radius);
    List<TagKey<Block>> categories = comfortCategories;
    boolean[] found = new boolean[categories.size()];
    int remaining = categories.size();
    boolean heatFound = false;

    BlockPos min = origin.offset(-radius, -radius, -radius);
    BlockPos max = origin.offset(radius, radius, radius);
    scan:
    for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
      if (!ComfortMath.withinRadius(
          pos.getX() - origin.getX(),
          pos.getY() - origin.getY(),
          pos.getZ() - origin.getZ(),
          radius)) {
        continue;
      }
      if (!level.isLoaded(pos)) {
        continue;
      }
      BlockState state = level.getBlockState(pos);
      if (!isActive(state)) {
        continue;
      }
      for (int i = 0; i < categories.size(); i++) {
        if (!found[i] && state.is(categories.get(i))) {
          found[i] = true;
          remaining--;
        }
      }
      if (!heatFound && state.is(HearthComfort.HEAT_SOURCES)) {
        heatFound = true;
      }
      if (remaining == 0 && heatFound) {
        break scan;
      }
    }

    List<String> foundNames = new ArrayList<>();
    List<String> missingNames = new ArrayList<>();
    for (int i = 0; i < categories.size(); i++) {
      String name = categories.get(i).location().getPath().substring(COMFORT_PREFIX.length());
      (found[i] ? foundNames : missingNames).add(name);
    }
    int comfort = ComfortMath.comfortScore(foundNames.size(), sheltered);
    return new ComfortResult(
        comfort, sheltered && heatFound, sheltered, heatFound, foundNames, missingNames);
  }

  private static boolean hasRoof(Level level, BlockPos head, int radius) {
    for (int dy = 1; dy <= radius; dy++) {
      BlockPos pos = head.above(dy);
      if (level.isLoaded(pos) && Roof.covers(level.getBlockState(pos))) {
        return true;
      }
    }
    return false;
  }

  private static boolean isActive(BlockState state) {
    return state.getOptionalValue(BlockStateProperties.LIT).orElse(true);
  }
}
