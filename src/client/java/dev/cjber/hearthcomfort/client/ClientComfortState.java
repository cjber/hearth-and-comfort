package dev.cjber.hearthcomfort.client;

/** Latest comfort values received from the server for the current connection. */
public final class ClientComfortState {
  private static int comfort;
  private static boolean atHome;
  private static int restSecondsLeft;

  private ClientComfortState() {}

  public static int comfort() {
    return comfort;
  }

  public static boolean atHome() {
    return atHome;
  }

  public static int restSecondsLeft() {
    return restSecondsLeft;
  }

  public static void update(int comfort, boolean atHome, int restSecondsLeft) {
    ClientComfortState.comfort = comfort;
    ClientComfortState.atHome = atHome;
    ClientComfortState.restSecondsLeft = restSecondsLeft;
  }

  public static void reset() {
    comfort = 0;
    atHome = false;
    restSecondsLeft = 0;
  }
}
