package pl.edu.pwr.warcaby.engine.state;

import java.util.List;
import java.util.Objects;
import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.GameEngine;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Stan końcowy partii (zasada 9) — przechowuje wynik gry i odrzuca dalsze ruchy oraz poddania.
 */
public class FinishedState implements GameState {
    private final GameOutcome outcome;

    public FinishedState(GameOutcome outcome) {
        this.outcome = Objects.requireNonNull(outcome, "Wynik gry nie może być null");
    }

    public GameOutcome getOutcome() {
        return outcome;
    }

    @Override
    public String getName() {
        return "FINISHED";
    }

    @Override
    public void startGame(GameEngine engine) {
        throw new IllegalStateException("Gra została już zakończona.");
    }

    @Override
    public MoveResult handleMove(GameEngine engine, PieceColor player, Move move) {
        return MoveResult.failure(ErrorCode.GAME_FINISHED,
                "Gra została już zakończona (" + outcome.formatSummary() + ").");
    }

    @Override
    public MoveResult handleResign(GameEngine engine, PieceColor player) {
        return MoveResult.failure(ErrorCode.GAME_FINISHED,
                "Gra została już zakończona.");
    }

    @Override
    public List<Move> getLegalMoves(GameEngine engine, PieceColor player) {
        return List.of();
    }
}
