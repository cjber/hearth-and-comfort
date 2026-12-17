package dev.cjber.hearthcomfort.logic;

public final class ComfortMath {
  public static final int COZY_COMFORT = 8;
  public static final int FULL_COMFORT = 12;

  private ComfortMath() {}

  public static int comfortScore(int distinctCategories, boolean sheltered) {
    return distinctCategories + (sheltered ? 1 : 0);
  }

  public static int restedDurationTicks(
      int baseDurationSeconds, int secondsPerComfort, int comfort) {
    int seconds = baseDurationSeconds + secondsPerComfort * comfort;
    return Math.max(0, seconds) * 20;
  }

  public static int restTicks(int restSeconds) {
    return Math.max(0, restSeconds) * 20;
  }

  public static int restSecondsLeft(int restTicksNeeded, int restTicks) {
    if (restTicksNeeded <= 0 || restTicks >= restTicksNeeded) {
      return 0;
    }
    int remaining = restTicksNeeded - Math.max(0, restTicks);
    return (remaining + 19) / 20;
  }

  public static boolean nightSkipped(long gameTimeElapsed, long dayTimeElapsed) {
    return dayTimeElapsed > gameTimeElapsed;
  }

  public static boolean withinRadius(int dx, int dy, int dz, int radius) {
    return dx * dx + dy * dy + dz * dz <= radius * radius;
  }

  public static int scanPhase(int uuidHash, int intervalTicks) {
    return Math.floorMod(uuidHash, intervalTicks);
  }
}
