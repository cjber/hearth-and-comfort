package dev.cjber.hearthcomfort.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HearthComfortConfigTest {
  @Test
  void eachLoaderSuppliesItsOwnConfigDirectory(@TempDir Path root) throws IOException {
    Path directory = root.resolve("config");
    Path file = directory.resolve("hearthcomfort.json");
    assertEquals(8, HearthComfortConfig.load(directory).comfortRadius);
    assertTrue(Files.isRegularFile(file));
    Files.writeString(file, "{\"comfortRadius\":99}");
    assertEquals(12, HearthComfortConfig.load(directory).comfortRadius);
    Files.writeString(file, "{");
    assertEquals(8, HearthComfortConfig.load(directory).comfortRadius);
    assertEquals("{", Files.readString(file));
  }

  @Test
  void defaultsAreUsableWithoutAConfigFile() {
    HearthComfortConfig config = new HearthComfortConfig();
    assertEquals(8, config.comfortRadius);
    assertEquals(20, config.restSeconds);
    assertEquals(480, config.baseDurationSeconds);
    assertEquals(60, config.secondsPerComfort);
    assertEquals(50, config.regenIntervalTicks);
    assertEquals(1.0, config.regenAmount);
    assertEquals(0.10, config.speedBonus);
    assertTrue(config.grantRestedOnSleep);
  }

  @Test
  void clampKeepsValuesInRange() {
    HearthComfortConfig config = new HearthComfortConfig();
    config.comfortRadius = 0;
    config.restSeconds = 999999;
    config.baseDurationSeconds = -10;
    config.secondsPerComfort = 999999;
    config.regenIntervalTicks = 0;
    config.regenAmount = 100.0;
    config.speedBonus = 5.0;
    config.clamp();

    assertEquals(1, config.comfortRadius);
    assertEquals(3600, config.restSeconds);
    assertEquals(0, config.baseDurationSeconds);
    assertEquals(3600, config.secondsPerComfort);
    assertEquals(1, config.regenIntervalTicks);
    assertEquals(20.0, config.regenAmount);
    assertEquals(1.0, config.speedBonus);
  }

  @Test
  void clampReplacesInvalidFloatingPointValuesWithDefaults() {
    HearthComfortConfig config = new HearthComfortConfig();
    config.regenAmount = Double.NaN;
    config.speedBonus = Double.POSITIVE_INFINITY;
    config.clamp();

    assertEquals(1.0, config.regenAmount);
    assertEquals(0.10, config.speedBonus);

    config.regenAmount = -4.0;
    config.speedBonus = -1.0;
    config.clamp();
    assertEquals(0.0, config.regenAmount);
    assertEquals(0.0, config.speedBonus);
  }
}
