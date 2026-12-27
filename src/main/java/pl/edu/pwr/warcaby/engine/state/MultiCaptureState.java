package pl.edu.pwr.warcaby.engine.state;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.GameEngine;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Stan trwającego bicia wielokrotnego (zasada 5).
 * Blokuje turę na jednym aktywnym pionie/damce i przechowuje listę pionów oczekujących na zdjęcie z planszy
 * po zakończeniu całej sekwencji skoków.
 */
public class MultiCaptureState implements GameState {
    private final Position activePiecePosition;
    private final List<Position> pendingCaptures;

    public MultiCaptureState(Position activePiecePosition, List<Position> pendingCaptures) {
        this.activePiecePosition = Objects.requireNonNull(activePiecePosition, "Pozycja aktywnej figury nie może być null");
        this.pendingCaptures = List.copyOf(Objects.requireNonNull(pendingCaptures, "Lista zbitych pionów nie może być null"));
    }

    public Position getActivePiecePosition() {
        return activePiecePosition;
    }

    public List<Position> getPendingCaptures() {
        return pendingCaptures;
    }

    @Override
    public String getName() {
        return "MULTI_CAPTURE";
    }

    @Override
    public void startGame(GameEngine engine) {
        throw new IllegalStateException("Gra została już rozpoczęta.");
    }

    @Override
    public MoveResult handleMove(GameEngine engine, PieceColor player, Move move) {
        if (player != engine.getCurrentTurn()) {
            return MoveResult.failure(ErrorCode.NOT_YOUR_TURN,
                    "To nie Twoja tura. Teraz ruch wykonują: " + engine.getCurrentTurn().getDisplayName() + ".");
        }
        if (!activePiecePosition.equals(move.getFrom())) {
            return MoveResult.failure(ErrorCode.MULTI_CAPTURE_IN_PROGRESS,
                    "Musisz kontynuować bicie wielokrotne figurą na polu "
                            + activePiecePosition.toNotation() + ".");
        }
        return engine.executeMultiCaptureStep(player, move, activePiecePosition, pendingCaptures);
    }

    @Override
    public MoveResult handleResign(GameEngine engine, PieceColor player) {
        return engine.executeResignation(player);
    }

    @Override
    public List<Move> getLegalMoves(GameEngine engine, PieceColor player) {
        if (player != engine.getCurrentTurn()) {
            return List.of();
        }
        return engine.getLegalMoveGenerator().getLegalMoves(
                engine.getBoard(), player, activePiecePosition, Set.copyOf(pendingCaptures));
    }
}
