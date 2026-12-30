package pl.edu.pwr.warcaby.client;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;
import pl.edu.pwr.warcaby.protocol.GameMode;

/**
 * Punkt wejścia konsolowego klienta Warcaby.
 * Użycie: ClientMain [host] [port] [pvp|bot] (domyślnie localhost 58901 pvp).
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
        int port = parsePort(args, out);
        GameMode mode = parseMode(args, out);

        ConsoleGameView view = new ConsoleGameView(out);
        NetworkClient client = new NetworkClient(view);

        try {
            out.println("Łączenie z serwerem " + host + ":" + port + " (tryb: " + mode + ")...");
            client.connect(host, port);
            client.sendJoin(mode);
        } catch (IOException ex) {
            out.println("Nie udało się połączyć z serwerem: " + ex.getMessage());
            return;
        }

        readCommandsLoop(client);
    }

    private static int parsePort(String[] args, PrintStream out) {
        if (args.length <= 1) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(args[1]);
        } catch (NumberFormatException ex) {
            out.println("Nieprawidłowy port: " + args[1] + ". Użyto domyślnego: " + DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }

    private static GameMode parseMode(String[] args, PrintStream out) {
        if (args.length <= 2) {
            return GameMode.PVP;
        }
        try {
            return GameMode.valueOf(args[2].trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            out.println("Nieprawidłowy tryb: " + args[2] + ". Użyto domyślnego: PVP.");
            return GameMode.PVP;
        }
    }

    private static void readCommandsLoop(NetworkClient client) {
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (client.isConnected() && scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }
                if (!handleUserInput(client, input)) {
                    break;
                }
            }
        } finally {
            client.close();
        }
    }

    private static boolean handleUserInput(NetworkClient client, String input) {
        String upper = input.toUpperCase(Locale.ROOT);
        if ("QUIT".equals(upper)) {
            client.sendQuit();
            return false;
        }
        if ("RESIGN".equals(upper)) {
            client.sendResign();
            return true;
        }
        client.sendMove(input);
        return true;
    }
}
