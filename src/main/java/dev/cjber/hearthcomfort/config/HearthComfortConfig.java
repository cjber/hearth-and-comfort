package dev.cjber.hearthcomfort.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HearthComfortConfig {
  private static final Logger LOGGER = LoggerFactory.getLogger("hearthcomfort");
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static final double DEFAULT_SPEED_BONUS = 0.10;
  private static final double DEFAULT_REGEN_AMOUNT = 1.0;

  public int comfortRadius = 8;
  public int restSeconds = 20;
  public int baseDurationSeconds = 480;
  public int secondsPerComfort = 60;
  public int regenIntervalTicks = 50;
  public double regenAmount = DEFAULT_REGEN_AMOUNT;
  public double speedBonus = DEFAULT_SPEED_BONUS;
  public boolean grantRestedOnSleep = true;
  public int hearthLogSeconds = 300;
  public int mugBonusSeconds = 180;

  public static HearthComfortConfig load(Path configDir) {
    Path path = configDir.resolve("hearthcomfort.json");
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
      LOGGER.warn("Could not read {}, using defaults without overwriting", path, e);
      return new HearthComfortConfig();
    }
  }

  void clamp() {
    comfortRadius = clamp(comfortRadius, 1, 12);
    restSeconds = clamp(restSeconds, 1, 3600);
    baseDurationSeconds = clamp(baseDurationSeconds, 0, 86400);
    secondsPerComfort = clamp(secondsPerComfort, 0, 3600);
    regenIntervalTicks = clamp(regenIntervalTicks, 1, 1200);
    regenAmount = clampDouble(regenAmount, 0.0, 20.0, DEFAULT_REGEN_AMOUNT);
    speedBonus = clampDouble(speedBonus, 0.0, 1.0, DEFAULT_SPEED_BONUS);
    hearthLogSeconds = clamp(hearthLogSeconds, 10, 86400);
    mugBonusSeconds = clamp(mugBonusSeconds, 0, 3600);
  }

  private static int clamp(int value, int min, int max) {
    return Math.max(min, Math.min(max, value));
  }

  private static double clampDouble(double value, double min, double max, double fallback) {
    if (!Double.isFinite(value)) {
      return fallback;
    }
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
      LOGGER.warn("Could not write {}", path, e);
    }
  }
}
