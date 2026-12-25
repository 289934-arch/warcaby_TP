package pl.edu.pwr.warcaby.protocol;

import java.util.List;
import java.util.Objects;
import pl.edu.pwr.warcaby.engine.GameEndReason;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.engine.MoveResult;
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

    public static ProtocolMessage join(GameMode mode) {
        Objects.requireNonNull(mode, "Tryb gry nie może być null");
        return new ProtocolMessage(MessageType.JOIN, mode.name());
    }

    public static ProtocolMessage joinBot(PieceColor preferredHumanColor) {
        Objects.requireNonNull(preferredHumanColor, "Kolor gracza nie może być null");
        return new ProtocolMessage(MessageType.JOIN, GameMode.BOT.name() + " " + preferredHumanColor.name());
    }

    public static ProtocolMessage move(String moveNotation) {
        return new ProtocolMessage(MessageType.MOVE, moveNotation);
    }

    public static ProtocolMessage resign() {
        return new ProtocolMessage(MessageType.RESIGN, "");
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

    public static ProtocolMessage legalMoves(List<Move> moves) {
        return new ProtocolMessage(MessageType.LEGAL_MOVES, LegalMovesCodec.encode(moves));
    }

    public static ProtocolMessage emptyLegalMoves() {
        return new ProtocolMessage(MessageType.LEGAL_MOVES, "");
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

    public static ProtocolMessage moveOk(PieceColor player, Move move, MoveResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append(player.name()).append(' ').append(move.toNotation());
        if (result.getCapturedPosition().isPresent()) {
            sb.append(" CAPTURED ").append(result.getCapturedPosition().get().toNotation());
        }
        if (result.isPromoted()) {
            sb.append(" PROMOTED");
        }
        if (result.isMultiCaptureContinuation()) {
            sb.append(" CONTINUE");
        }
        return new ProtocolMessage(MessageType.MOVE_OK, sb.toString());
    }

    public static ProtocolMessage gameOver(GameOutcome outcome) {
        Objects.requireNonNull(outcome, "Wynik gry nie może być null");
        if (outcome.isDraw()) {
            return new ProtocolMessage(MessageType.GAME_OVER, "DRAW " + outcome.getReason().name());
        }
        return new ProtocolMessage(MessageType.GAME_OVER,
                "WIN " + outcome.getReason().name() + " " + outcome.getWinner().orElseThrow().name());
    }

    public static GameOutcome parseGameOver(String payload) {
        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException("Pusty komunikat GAME_OVER");
        }
        String[] parts = payload.trim().split("\\s+");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Nieprawidłowy format GAME_OVER: " + payload);
        }
        GameEndReason reason = GameEndReason.valueOf(parts[1]);
        if ("DRAW".equals(parts[0])) {
            return GameOutcome.draw(reason);
        }
        if ("WIN".equals(parts[0]) && parts.length >= 3) {
            PieceColor winner = PieceColor.valueOf(parts[2]);
            return GameOutcome.win(winner, reason);
        }
        throw new IllegalArgumentException("Nieprawidłowy format GAME_OVER: " + payload);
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
