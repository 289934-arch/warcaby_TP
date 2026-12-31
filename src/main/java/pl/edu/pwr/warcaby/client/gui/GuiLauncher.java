package pl.edu.pwr.warcaby.client.gui;

/**
 * Punkt wejścia do klienta GUI JavaFX niewymagający dodatkowych argumentów --module-path.
 * Użycie: GuiLauncher [host] [port] (domyślnie localhost 58901).
 */
public final class GuiLauncher {

    private GuiLauncher() {
    }

    public static void main(String[] args) {
        CheckersGuiApp.launchApp(args);
    }
}
