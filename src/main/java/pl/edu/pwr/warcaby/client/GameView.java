package pl.edu.pwr.warcaby.client;

import java.util.List;
import java.util.Map;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Wzorzec Observer — abstrakcja widoku po stronie klienta.
 * Implementowana zarówno przez widok konsolowy ({@link ConsoleGameView}),
 * jak i graficzny interfejs JavaFX ({@code CheckersGuiView}) bez zmian w {@link NetworkClient}.
 */
public interface GameView {

    void onWelcome(PieceColor assignedColor);

    void onInfo(String message);

    void onBoardUpdated(String serializedBoard);

    default void onLegalMovesUpdated(Map<Position, List<Position>> legalMoves) {
        // Domyślnie puste dla widoków konsolowych niepodświetlających pól
    }

    void onTurnChanged(PieceColor currentTurn);

    void onMoveConfirmed(PieceColor player, String moveNotation, String capturedNotation);

    default void onMoveConfirmed(PieceColor player, String moveNotation, String capturedNotation,
                                 boolean promoted, boolean continuation) {
        onMoveConfirmed(player, moveNotation, capturedNotation);
    }

    default void onGameOver(GameOutcome outcome) {
        // Domyślnie puste dla widoków reagujących wyłącznie na INFO
    }

    void onError(String code, String message);

    void onOpponentLeft();

    void onDisconnected(String reason);
}
