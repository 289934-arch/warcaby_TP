package pl.edu.pwr.warcaby.client;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;

/**
 * Punkt wejścia konsolowego klienta Warcaby.
 * Użycie: ClientMain [host] [port] (domyślnie localhost 58901).
 */
public final class ClientMain {
    public static final String DEFAULT_HOST = "localhost";
    public static final int DEFAULT_PORT = 58901;

    private ClientMain() {
    }

    public static void main(String[] args) {
        run(args, System.out);
    }

    static void run(String[] args, PrintStream out) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = DEFAULT_PORT;
        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException ex) {
                out.println("Nieprawidłowy port: " + args[1] + ". Użyto domyślnego: " + DEFAULT_PORT);
            }
        }

        ConsoleGameView view = new ConsoleGameView(out);
        NetworkClient client = new NetworkClient(view);

        try {
            out.println("Łączenie z serwerem " + host + ":" + port + "...");
            client.connect(host, port);
        } catch (IOException ex) {
            out.println("Nie udało się połączyć z serwerem: " + ex.getMessage());
            return;
        }

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (client.isConnected() && scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }
                if ("QUIT".equals(input.toUpperCase(Locale.ROOT))) {
                    client.sendQuit();
                    break;
                }
                client.sendMove(input);
            }
        } finally {
            client.close();
        }
    }
}
