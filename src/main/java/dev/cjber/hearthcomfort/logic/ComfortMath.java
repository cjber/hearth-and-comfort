package dev.cjber.hearthcomfort.logic;

public final class ComfortMath {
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
}
