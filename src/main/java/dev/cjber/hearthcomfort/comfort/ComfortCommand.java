package dev.cjber.hearthcomfort.comfort;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import dev.cjber.hearthcomfort.HearthComfort;
import dev.cjber.hearthcomfort.config.HearthComfortConfig;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** {@code /comfort}: says what raises or lowers the comfort of the spot the player stands in. */
public final class ComfortCommand {
  private ComfortCommand() {}

  public static void register(HearthComfortConfig config) {
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> register(dispatcher, config));
  }

  private static void register(
      CommandDispatcher<CommandSourceStack> dispatcher, HearthComfortConfig config) {
    dispatcher.register(Commands.literal("comfort").executes(ctx -> run(ctx, config)));
  }

  private static int run(CommandContext<CommandSourceStack> ctx, HearthComfortConfig config)
      throws com.mojang.brigadier.exceptions.CommandSyntaxException {
    ServerPlayer player = ctx.getSource().getPlayerOrException();
    ComfortResult result = ComfortScanner.scan(player, config.comfortRadius);
    int max = result.found().size() + result.missing().size() + 1;
    send(ctx, Component.translatable("command.hearthcomfort.comfort", result.comfort(), max));
    send(
        ctx,
        Component.translatable(
            result.sheltered() ? "command.hearthcomfort.roof" : "command.hearthcomfort.no_roof"));
    send(
        ctx,
        Component.translatable(
            result.heated() ? "command.hearthcomfort.fire" : "command.hearthcomfort.no_fire"));
    if (!result.found().isEmpty()) {
      send(ctx, Component.translatable("command.hearthcomfort.found", kinds(result.found())));
    }
    if (!result.missing().isEmpty()) {
      send(ctx, Component.translatable("command.hearthcomfort.missing", kinds(result.missing())));
    }
    return result.comfort();
  }

  private static void send(CommandContext<CommandSourceStack> ctx, Component message) {
    ctx.getSource().sendSuccess(() -> message, false);
  }

  private static Component kinds(List<String> names) {
    Component joined = Component.empty();
    for (int i = 0; i < names.size(); i++) {
      String name = names.get(i);
      if (i > 0) {
        joined = joined.copy().append(", ");
      }
      joined =
          joined
              .copy()
              .append(
                  Component.translatableWithFallback(
                      "comfort." + HearthComfort.MOD_ID + "." + name, name.replace('_', ' ')));
    }
    return joined;
  }
}
