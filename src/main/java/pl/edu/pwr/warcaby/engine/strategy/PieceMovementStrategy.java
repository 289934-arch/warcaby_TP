package pl.edu.pwr.warcaby.engine.strategy;

import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;

/**
 * Wzorzec Strategy — określa legalne ruchy i bicia dla konkretnego typu figury (MAN, w przyszłości KING).
 */
public interface PieceMovementStrategy {
    MoveResult validateMove(Board board, Piece piece, Move move);
}
