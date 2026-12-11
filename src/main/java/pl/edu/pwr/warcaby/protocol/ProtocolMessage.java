package pl.edu.pwr.warcaby.protocol;

import java.util.Objects;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Niemutowalna wiadomość protokołu tekstowego klient-serwer.
 */
public final class ProtocolMessage {
    private final MessageType type;
    private final String payload;

    public ProtocolMessage(MessageType type, String payload) {
        this.type = Objects.requireNonNull(type, "Typ wiadomości nie może być null");
        this.payload = payload == null ? "" : payload;
    }

    public static ProtocolMessage move(String moveNotation) {
        return new ProtocolMessage(MessageType.MOVE, moveNotation);
    }

    public static ProtocolMessage quit() {
        return new ProtocolMessage(MessageType.QUIT, "");
    }

    public static ProtocolMessage welcome(PieceColor color) {
        return new ProtocolMessage(MessageType.WELCOME, color.name());
    }

    public static ProtocolMessage info(String message) {
        return new ProtocolMessage(MessageType.INFO, message);
    }

    public static ProtocolMessage board(String serializedBoard) {
        return new ProtocolMessage(MessageType.BOARD, serializedBoard);
    }

    public static ProtocolMessage turn(PieceColor color) {
        return new ProtocolMessage(MessageType.TURN, color.name());
    }

    public static ProtocolMessage moveOk(PieceColor player, Move move, Position capturedPosition) {
        StringBuilder sb = new StringBuilder();
        sb.append(player.name()).append(' ').append(move.toNotation());
        if (capturedPosition != null) {
            sb.append(" CAPTURED ").append(capturedPosition.toNotation());
        }
        return new ProtocolMessage(MessageType.MOVE_OK, sb.toString());
    }

    public static ProtocolMessage error(String code, String message) {
        Objects.requireNonNull(code, "Kod błędu nie może być null");
        return new ProtocolMessage(MessageType.ERROR, code + " " + message);
    }

    public static ProtocolMessage opponentLeft() {
        return new ProtocolMessage(MessageType.OPPONENT_LEFT, "");
    }

    public MessageType getType() {
        return type;
    }

    public String getPayload() {
        return payload;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProtocolMessage other)) {
            return false;
        }
        return type == other.type && payload.equals(other.payload);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, payload);
    }

    @Override
    public String toString() {
        return payload.isEmpty() ? type.name() : type.name() + " " + payload;
    }
}
