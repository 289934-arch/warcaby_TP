package pl.edu.pwr.warcaby.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.protocol.GameMode;
import pl.edu.pwr.warcaby.protocol.ProtocolCodec;
import pl.edu.pwr.warcaby.protocol.ProtocolMessage;

/**
 * Warstwa sieciowa klienta TCP. Nasłuchuje komunikatów z serwera w osobnym wątku
 * i deleguje ich obsługę do abstrakcji {@link GameView} (konsola lub JavaFX GUI).
 */
public class NetworkClient {
    private final GameView view;
    private final ProtocolMessageDispatcher dispatcher;
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private volatile boolean connected;

    public NetworkClient(GameView view) {
        this.view = Objects.requireNonNull(view, "Widok gry nie może być null");
        this.dispatcher = new ProtocolMessageDispatcher(this.view, this::close);
    }

    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        connected = true;

        Thread listenerThread = new Thread(this::listenLoop, "warcaby-client-listener");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    public void sendJoin(GameMode mode) {
        send(ProtocolMessage.join(mode));
    }

    public void sendJoinBot(PieceColor preferredHumanColor) {
        send(ProtocolMessage.joinBot(preferredHumanColor));
    }

    public void sendMove(String moveNotation) {
        send(ProtocolMessage.move(moveNotation));
    }

    public void sendResign() {
        send(ProtocolMessage.resign());
    }

    public void sendQuit() {
        send(ProtocolMessage.quit());
        close();
    }

    public void send(ProtocolMessage message) {
        if (!connected || writer == null) {
            return;
        }
        synchronized (writer) {
            writer.println(ProtocolCodec.encode(message));
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public void close() {
        if (!connected) {
            return;
        }
        connected = false;
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Zamykanie połączenia po stronie klienta
            }
        }
    }

    private void listenLoop() {
        try {
            while (connected) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                if (!line.isBlank()) {
                    dispatcher.dispatch(line);
                }
            }
            if (connected) {
                connected = false;
                view.onDisconnected("Serwer zamknął połączenie.");
            }
        } catch (IOException ex) {
            if (connected) {
                connected = false;
                view.onDisconnected("Utracono połączenie z serwerem: " + ex.getMessage());
            }
        }
    }
}
