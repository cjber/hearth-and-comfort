package dev.cjber.hearthcomfort.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.cjber.hearthcomfort.HearthComfort;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class HearthComfortConfig {
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static final double DEFAULT_SPEED_BONUS = 0.10;

  public int comfortRadius = 8;
  public int restSeconds = 20;
  public int baseDurationSeconds = 480;
  public int secondsPerComfort = 60;
  public int regenIntervalTicks = 50;
  public double speedBonus = DEFAULT_SPEED_BONUS;

  public static HearthComfortConfig load() {
    Path path = FabricLoader.getInstance().getConfigDir().resolve("hearthcomfort.json");
    if (!Files.exists(path)) {
      HearthComfortConfig config = new HearthComfortConfig();
      save(path, config);
      return config;
    }
    try (Reader reader = Files.newBufferedReader(path)) {
      HearthComfortConfig loaded = GSON.fromJson(reader, HearthComfortConfig.class);
      HearthComfortConfig config = loaded != null ? loaded : new HearthComfortConfig();
      config.clamp();
      save(path, config);
      return config;
    } catch (IOException | JsonParseException e) {
      HearthComfort.LOGGER.warn("Could not read {}, using defaults without overwriting", path, e);
      return new HearthComfortConfig();
    }
  }

  private void clamp() {
    comfortRadius = clamp(comfortRadius, 1, 12);
    restSeconds = clamp(restSeconds, 1, 3600);
    baseDurationSeconds = clamp(baseDurationSeconds, 0, 86400);
    secondsPerComfort = clamp(secondsPerComfort, 0, 3600);
    regenIntervalTicks = clamp(regenIntervalTicks, 1, 1200);
    if (!Double.isFinite(speedBonus)) {
      speedBonus = DEFAULT_SPEED_BONUS;
    } else {
      speedBonus = Math.max(0.0, Math.min(1.0, speedBonus));
    }
  }

  private static int clamp(int value, int min, int max) {
    return Math.max(min, Math.min(max, value));
  }

  private static void save(Path path, HearthComfortConfig config) {
    try {
      if (path.getParent() != null) {
        Files.createDirectories(path.getParent());
      }
      try (Writer writer = Files.newBufferedWriter(path)) {
        GSON.toJson(config, writer);
      }
    } catch (IOException e) {
      HearthComfort.LOGGER.warn("Could not write {}", path, e);
    }
  }
}
