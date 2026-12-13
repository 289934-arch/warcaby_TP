package pl.edu.pwr.warcaby.server;

import java.io.IOException;
import java.io.PrintStream;

/**
 * Punkt wejścia aplikacji serwerowej Warcaby.
 * Użycie: ServerMain [port] (domyślnie 58901).
 */
public final class ServerMain {
    public static final int DEFAULT_PORT = 58901;

    private ServerMain() {
    }

    public static void main(String[] args) {
        run(args, System.out);
    }

    static void run(String[] args, PrintStream out) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ex) {
                out.println("Nieprawidłowy numer portu: " + args[0] + ". Użyto domyślnego: " + DEFAULT_PORT);
            }
        }

        CheckersServer server = new CheckersServer(port, out);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        try {
            server.start();
        } catch (IOException ex) {
            out.println("[SERWER] Błąd uruchomienia serwera: " + ex.getMessage());
        }
    }
}
