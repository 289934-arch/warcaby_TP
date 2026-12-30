package pl.edu.pwr.warcaby.client;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;
import pl.edu.pwr.warcaby.protocol.LegalMovesCodec;
import pl.edu.pwr.warcaby.protocol.ProtocolCodec;
import pl.edu.pwr.warcaby.protocol.ProtocolMessage;

/**
 * Tłumaczy odebrane z gniazda TCP komunikaty protokołu na wywołania obserwatora {@link GameView}.
 */
class ProtocolMessageDispatcher {
    private final GameView view;
    private final Runnable onDisconnectRequired;

    ProtocolMessageDispatcher(GameView view, Runnable onDisconnectRequired) {
        this.view = Objects.requireNonNull(view, "Widok gry nie może być null");
        this.onDisconnectRequired = Objects.requireNonNull(onDisconnectRequired, "Akcja rozłączenia nie może być null");
    }

    void dispatch(String rawLine) {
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
            case LEGAL_MOVES -> handleLegalMoves(payload);
            case TURN -> view.onTurnChanged(PieceColor.valueOf(payload));
            case MOVE_OK -> handleMoveOk(payload);
            case GAME_OVER -> handleGameOver(payload);
            case ERROR -> handleError(payload);
            case OPPONENT_LEFT -> {
                view.onOpponentLeft();
                onDisconnectRequired.run();
            }
            default -> view.onInfo(rawLine);
        }
    }

    private void handleLegalMoves(String payload) {
        try {
            Map<Position, List<Position>> legalMoves = LegalMovesCodec.decode(payload);
            view.onLegalMovesUpdated(legalMoves);
        } catch (IllegalArgumentException ex) {
            view.onError("PROTOCOL_ERROR", ex.getMessage());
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
        String captured = null;
        boolean promoted = false;
        boolean continuation = false;

        int index = 2;
        while (index < parts.length) {
            String token = parts[index];
            if ("CAPTURED".equals(token) && index + 1 < parts.length) {
                captured = parts[index + 1];
                index += 2;
            } else if ("PROMOTED".equals(token)) {
                promoted = true;
                index++;
            } else if ("CONTINUE".equals(token)) {
                continuation = true;
                index++;
            } else {
                index++;
            }
        }
        view.onMoveConfirmed(player, moveNotation, captured, promoted, continuation);
    }

    private void handleGameOver(String payload) {
        try {
            GameOutcome outcome = ProtocolMessage.parseGameOver(payload);
            view.onGameOver(outcome);
        } catch (IllegalArgumentException ex) {
            view.onError("PROTOCOL_ERROR", ex.getMessage());
        }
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
