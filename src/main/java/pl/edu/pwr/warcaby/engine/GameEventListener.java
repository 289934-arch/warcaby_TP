package pl.edu.pwr.warcaby.engine;

import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Wzorzec Observer — powiadamianie o kluczowych zdarzeniach rozgrywki.
 * Pozwala rozdzielić silnik gry od sieci (Iteracja 1) oraz łatwo podpiąć zapis do bazy danych (Iteracja 3).
 */
public interface GameEventListener {

    void onGameStarted(Board board, PieceColor currentTurn);

    void onMoveExecuted(PieceColor player, Move move, Position capturedPosition, Board board, PieceColor nextTurn);
}
