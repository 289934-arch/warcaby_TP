package pl.edu.pwr.warcaby.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.protocol.GameMode;
import pl.edu.pwr.warcaby.protocol.MessageType;
import pl.edu.pwr.warcaby.protocol.MoveNotationParser;
import pl.edu.pwr.warcaby.protocol.ProtocolCodec;
import pl.edu.pwr.warcaby.protocol.ProtocolMessage;

/**
 * Obsługa pojedynczego połączenia TCP gracza w dedykowanym wątku serwera.
 * Obsługuje wybór trybu (JOIN PVP / JOIN BOT), przesyłanie ruchów, poddanie partii (RESIGN) i rozłączenie.
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final CheckersServer server;
    private final BufferedReader reader;
    private final PrintWriter writer;
    private volatile PieceColor color;
    private volatile GameSession session;
    private volatile boolean closed;

    public ClientHandler(Socket socket, CheckersServer server) throws IOException {
        this.socket = Objects.requireNonNull(socket, "Socket nie może być null");
        this.server = Objects.requireNonNull(server, "Serwer nie może być null");
        this.reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.writer = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    public void attachToSession(GameSession targetSession, PieceColor assignedColor) {
        this.session = Objects.requireNonNull(targetSession, "Sesja gry nie może być null");
        this.color = Objects.requireNonNull(assignedColor, "Kolor gracza nie może być null");
    }

    public PieceColor getColor() {
        return color;
    }

    public String getRemoteAddress() {
        return String.valueOf(socket.getRemoteSocketAddress());
    }

    public void sendMessage(ProtocolMessage message) {
        synchronized (writer) {
            if (!closed) {
                writer.println(ProtocolCodec.encode(message));
            }
        }
    }

    @Override
    public void run() {
        try {
            while (!closed) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                if (line.isBlank()) {
                    continue;
                }
                if (!handleLine(line)) {
                    break;
                }
            }
        } catch (IOException ignored) {
            // Rozłączenie klienta lub zamknięcie gniazda kończy pętlę odczytu
        } finally {
            close();
            GameSession currentSession = session;
            PieceColor currentColor = color;
            if (currentSession != null && currentColor != null) {
                currentSession.handleDisconnect(currentColor);
            }
        }
    }

    private boolean handleLine(String line) {
        ProtocolMessage message;
        try {
            message = ProtocolCodec.decode(line);
        } catch (IllegalArgumentException ex) {
            sendMessage(ProtocolMessage.error(ErrorCode.INVALID_SYNTAX.name(), ex.getMessage()));
            return true;
        }

        if (message.getType() == MessageType.QUIT) {
            return false;
        }

        if (message.getType() == MessageType.JOIN) {
            handleJoin(message.getPayload());
            return true;
        }

        if (session == null || color == null) {
            sendMessage(ProtocolMessage.error(ErrorCode.GAME_NOT_STARTED.name(),
                    "Najpierw dołącz do gry poleceniem JOIN PVP lub JOIN BOT."));
            return true;
        }

        if (message.getType() == MessageType.MOVE) {
            try {
                Move move = MoveNotationParser.parseMove(message.getPayload());
                session.handleMove(color, move);
            } catch (IllegalArgumentException ex) {
                sendMessage(ProtocolMessage.error(ErrorCode.INVALID_SYNTAX.name(), ex.getMessage()));
            }
            return true;
        }

        if (message.getType() == MessageType.RESIGN) {
            session.handleResign(color);
            return true;
        }

        sendMessage(ProtocolMessage.error(ErrorCode.INVALID_SYNTAX.name(),
                "Nieobsługiwana komenda klienta: " + message.getType()));
        return true;
    }

    private void handleJoin(String payload) {
        if (session != null) {
            sendMessage(ProtocolMessage.error(ErrorCode.INVALID_SYNTAX.name(),
                    "Klient został już przypisany do aktywnej sesji."));
            return;
        }
        String normalized = payload.trim().toUpperCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            server.joinPvp(this);
            return;
        }
        String[] parts = normalized.split("\\s+");
        try {
            GameMode mode = GameMode.valueOf(parts[0]);
            if (mode == GameMode.PVP) {
                server.joinPvp(this);
            } else {
                PieceColor preferredColor = parts.length >= 2
                        ? PieceColor.valueOf(parts[1])
                        : PieceColor.WHITE;
                server.joinBot(this, preferredColor);
            }
        } catch (IllegalArgumentException ex) {
            sendMessage(ProtocolMessage.error(ErrorCode.INVALID_SYNTAX.name(),
                    "Nieprawidłowy tryb JOIN (oczekiwano JOIN PVP lub JOIN BOT [WHITE|BLACK])."));
        }
    }

    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            socket.close();
        } catch (IOException ignored) {
            // Gniazdo mogło być już zamknięte
        }
    }
}
