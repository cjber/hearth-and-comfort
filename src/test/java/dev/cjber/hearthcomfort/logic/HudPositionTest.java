package dev.cjber.hearthcomfort.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HudPositionTest {
  @Test
  void leavesRoomForTheOffhandAndHotbar() {
    assertEquals(new HudPosition(445, 345), HudPosition.place(640, 360, 62, 90));
  }

  @Test
  void movesBothLinesAboveTheHotbarWhenEitherIsTooWide() {
    var timer = HudPosition.place(320, 240, 48, 120);
    assertEquals(timer, HudPosition.place(320, 240, 120, 48));
    assertTrue(timer.x() >= 0 && timer.x() + 120 <= 318);
    assertTrue(timer.y() + 9 <= 240 - 22);
  }
}
