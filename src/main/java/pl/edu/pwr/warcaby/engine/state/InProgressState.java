package pl.edu.pwr.warcaby.engine.state;

import java.util.List;
import java.util.Set;
import pl.edu.pwr.warcaby.engine.GameEngine;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Stan aktywnej rozgrywki — przyjmuje i waliduje ruchy naprzemiennych graczy oraz poddanie partii.
 */
public class InProgressState implements GameState {

    @Override
    public String getName() {
        return "IN_PROGRESS";
    }

    @Override
    public void startGame(GameEngine engine) {
        throw new IllegalStateException("Gra została już rozpoczęta.");
    }

    @Override
    public MoveResult handleMove(GameEngine engine, PieceColor player, Move move) {
        return engine.executeValidatedMove(player, move);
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
        return engine.getLegalMoveGenerator().getLegalMoves(engine.getBoard(), player, null, Set.of());
    }
}
