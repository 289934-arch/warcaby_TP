package pl.edu.pwr.warcaby.bot;

import java.util.List;
import java.util.Optional;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Wzorzec Strategy — strategia wyboru ruchu przez bota działającego po stronie serwera.
 */
public interface BotMoveStrategy {

    Optional<Move> chooseMove(List<Move> legalMoves, Board board, PieceColor botColor);
}
