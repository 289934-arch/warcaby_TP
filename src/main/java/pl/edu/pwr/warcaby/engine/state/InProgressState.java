package pl.edu.pwr.warcaby.engine.state;

import pl.edu.pwr.warcaby.engine.GameEngine;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Stan aktywnej rozgrywki — przyjmuje i waliduje ruchy naprzemiennych graczy.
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
}
