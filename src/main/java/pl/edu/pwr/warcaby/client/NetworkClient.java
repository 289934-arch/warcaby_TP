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
import pl.edu.pwr.warcaby.protocol.ProtocolCodec;
import pl.edu.pwr.warcaby.protocol.ProtocolMessage;

/**
 * Warstwa sieciowa klienta TCP. Nasłuchuje komunikatów z serwera w osobnym wątku
 * i deleguje ich obsługę do abstrakcji {@link GameView}.
 */
public class NetworkClient {
    private final GameView view;
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private volatile boolean connected;

    public NetworkClient(GameView view) {
        this.view = Objects.requireNonNull(view, "Widok gry nie może być null");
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

    public void sendMove(String moveNotation) {
        send(ProtocolMessage.move(moveNotation));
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
                    dispatchMessage(line);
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

    private void dispatchMessage(String rawLine) {
        ProtocolMessage message;
        try {
            message = ProtocolCodec.decode(rawLine);
        } catch (IllegalArgumentException ex) {
            view.onError("PROTOCOL_ERROR", ex.getMessage());
            return;
        }

        String payload = message.getPayload();
        switch (message.getType()) {
            case WELCOME -> view.onWelcome(PieceColor.valueOf(payload));
            case INFO -> view.onInfo(payload);
            case BOARD -> view.onBoardUpdated(payload);
            case TURN -> view.onTurnChanged(PieceColor.valueOf(payload));
            case MOVE_OK -> handleMoveOk(payload);
            case ERROR -> handleError(payload);
            case OPPONENT_LEFT -> {
                view.onOpponentLeft();
                close();
            }
            default -> view.onInfo(rawLine);
        }
    }

    private void handleMoveOk(String payload) {
        String[] parts = payload.split("\\s+");
        if (parts.length < 2) {
            view.onInfo("Ruch zaakceptowany: " + payload);
            return;
        }
        PieceColor player = PieceColor.valueOf(parts[0]);
        String moveNotation = parts[1];
        String captured = parts.length >= 4 && "CAPTURED".equals(parts[2]) ? parts[3] : null;
        view.onMoveConfirmed(player, moveNotation, captured);
    }

    private void handleError(String payload) {
        int spaceIdx = payload.indexOf(' ');
        if (spaceIdx < 0) {
            view.onError(payload, "Błąd ruchu.");
        } else {
            view.onError(payload.substring(0, spaceIdx), payload.substring(spaceIdx + 1));
        }
    }
}
