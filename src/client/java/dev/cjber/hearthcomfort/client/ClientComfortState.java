package dev.cjber.hearthcomfort.client;

/** Latest comfort values received from the server for the current connection. */
public final class ClientComfortState {
  private static int comfort;
  private static boolean atHome;

  private ClientComfortState() {}

  public static int comfort() {
    return comfort;
  }

  public static boolean atHome() {
    return atHome;
  }

  static void update(int comfort, boolean atHome) {
    ClientComfortState.comfort = comfort;
    ClientComfortState.atHome = atHome;
  }

  static void reset() {
    comfort = 0;
    atHome = false;
  }
}
