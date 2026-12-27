package pl.edu.pwr.warcaby.engine;

import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Wzorzec Observer — powiadamianie o kluczowych zdarzeniach rozgrywki.
 * Rozdziela silnik gry od warstwy sieciowej (serwer), bota oraz ewentualnego zapisu do bazy danych.
 */
public interface GameEventListener {

    void onGameStarted(Board board, PieceColor currentTurn);

    default void onMoveExecuted(PieceColor player, Move move, Position capturedPosition,
                                Board board, PieceColor nextTurn) {
        // Domyślny mostek zachowujący kompatybilność wsteczną z obserwatorami Iteracji 1
    }

    default void onMoveExecuted(PieceColor player, Move move, MoveResult result,
                                Board board, PieceColor nextTurn) {
        onMoveExecuted(player, move, result.getCapturedPosition().orElse(null), board, nextTurn);
    }

    default void onGameEnded(GameOutcome outcome, Board board) {
        // Domyślna implementacja dla obserwatorów reagujących wyłącznie na start i ruchy
    }
}
