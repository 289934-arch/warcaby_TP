package pl.edu.pwr.warcaby.engine.strategy;

import java.util.List;
import java.util.Set;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Wzorzec Strategy — określa legalne ruchy i bicia dla konkretnego typu figury (MAN, KING).
 */
public interface PieceMovementStrategy {

    MoveResult validateMove(Board board, Piece piece, Move move);

    /**
     * Generuje wszystkie poprawne ruchy zwykłe (bez bicia) dla figury stojącej na polu {@code from}.
     */
    List<Move> generateSimpleMoves(Board board, Position from, Piece piece);

    /**
     * Generuje wszystkie pojedyncze skoki bicia dla figury stojącej na polu {@code from},
     * z wykluczeniem pionów już zbitych w bieżącej sekwencji bić wielokrotnych.
     */
    List<CaptureStep> generateCaptureSteps(Board board, Position from, Piece piece, Set<Position> alreadyCaptured);
}
