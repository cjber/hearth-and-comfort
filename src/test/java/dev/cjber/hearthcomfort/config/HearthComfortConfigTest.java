package dev.cjber.hearthcomfort.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HearthComfortConfigTest {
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
    assertFalse(Double.isNaN(config.regenAmount));
  }
}
