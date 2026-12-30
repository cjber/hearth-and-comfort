package dev.cjber.hearthcomfort.logic;

public record HudPosition(int x, int y) {
  public static HudPosition place(int width, int height, int comfortWidth, int timerWidth) {
    int x = width / 2 + 91 + 30 + 4;
    int textWidth = Math.max(comfortWidth, timerWidth);
    if (x + textWidth <= width - 2) {
      return new HudPosition(x, height - 15);
    }
    // Keep both lines together above the hotbar, survival meters and action bar.
    return new HudPosition(Math.max(2, width - textWidth - 2), height - 84);
  }
}
