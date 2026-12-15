package dev.cjber.hearthcomfort.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ComfortMathTest {
  @Test
  void addsOneForShelter() {
    assertEquals(0, ComfortMath.comfortScore(0, false));
    assertEquals(3, ComfortMath.comfortScore(3, false));
    assertEquals(1, ComfortMath.comfortScore(0, true));
    assertEquals(4, ComfortMath.comfortScore(3, true));
  }

  @Test
  void durationIsBasePlusPerComfortInTicks() {
    assertEquals(9600, ComfortMath.restedDurationTicks(480, 60, 0));
    assertEquals(15600, ComfortMath.restedDurationTicks(480, 60, 5));
    assertEquals(20 * 15, ComfortMath.restedDurationTicks(3, 4, 3));
  }

  @Test
  void restThresholdIsSecondsInTicks() {
    assertEquals(400, ComfortMath.restTicks(20));
    assertEquals(0, ComfortMath.restTicks(0));
  }
}
