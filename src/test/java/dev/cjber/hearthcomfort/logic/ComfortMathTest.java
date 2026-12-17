package dev.cjber.hearthcomfort.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

  @Test
  void restSecondsLeftRoundsUpAndStopsAtZero() {
    assertEquals(20, ComfortMath.restSecondsLeft(400, 0));
    assertEquals(20, ComfortMath.restSecondsLeft(400, 1));
    assertEquals(19, ComfortMath.restSecondsLeft(400, 20));
    assertEquals(1, ComfortMath.restSecondsLeft(400, 399));
    assertEquals(0, ComfortMath.restSecondsLeft(400, 400));
    assertEquals(0, ComfortMath.restSecondsLeft(400, 450));
    assertEquals(0, ComfortMath.restSecondsLeft(0, 0));
    assertEquals(20, ComfortMath.restSecondsLeft(400, -5));
  }

  @Test
  void nightWasSkippedOnlyWhenDayTimeAdvancedFaster() {
    assertTrue(ComfortMath.nightSkipped(20, 1000));
    assertFalse(ComfortMath.nightSkipped(100, 100));
    assertFalse(ComfortMath.nightSkipped(100, 50));
  }

  @Test
  void radiusCheckIsSpherical() {
    assertTrue(ComfortMath.withinRadius(8, 0, 0, 8));
    assertTrue(ComfortMath.withinRadius(4, 4, 4, 8));
    assertFalse(ComfortMath.withinRadius(8, 8, 0, 8));
    assertFalse(ComfortMath.withinRadius(9, 0, 0, 8));
  }

  @Test
  void scanPhaseIsWithinIntervalAndHandlesNegativeHashes() {
    assertEquals(3, ComfortMath.scanPhase(23, 20));
    assertEquals(17, ComfortMath.scanPhase(-3, 20));
  }
}
