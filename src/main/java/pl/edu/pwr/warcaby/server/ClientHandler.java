package pl.edu.pwr.warcaby.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.protocol.MessageType;
import pl.edu.pwr.warcaby.protocol.MoveNotationParser;
import pl.edu.pwr.warcaby.protocol.ProtocolCodec;
import pl.edu.pwr.warcaby.protocol.ProtocolMessage;

/**
 * Obsługa pojedynczego połączenia TCP gracza w dedykowanym wątku serwera.
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final PieceColor color;
    private final GameSession session;
    private final BufferedReader reader;
    private final PrintWriter writer;
    private volatile boolean closed;

    public ClientHandler(Socket socket, PieceColor color, GameSession session) throws IOException {
        this.socket = Objects.requireNonNull(socket, "Socket nie może być null");
        this.color = Objects.requireNonNull(color, "Kolor gracza nie może być null");
        this.session = Objects.requireNonNull(session, "Sesja gry nie może być null");
        this.reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.writer = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    public PieceColor getColor() {
        return color;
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
            session.handleDisconnect(color);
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

        if (message.getType() == MessageType.MOVE) {
            try {
                Move move = MoveNotationParser.parseMove(message.getPayload());
                session.handleMove(color, move);
            } catch (IllegalArgumentException ex) {
                sendMessage(ProtocolMessage.error(ErrorCode.INVALID_SYNTAX.name(), ex.getMessage()));
            }
            return true;
        }

        sendMessage(ProtocolMessage.error(ErrorCode.INVALID_SYNTAX.name(),
                "Nieobsługiwana komenda klienta: " + message.getType()));
        return true;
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
