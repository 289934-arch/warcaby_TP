package pl.edu.pwr.warcaby.client;

import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Wzorzec Observer — abstrakcja widoku po stronie klienta.
 * W Iteracji 1 implementowana przez {@link ConsoleGameView}, a w Iteracji 2 może zostać
 * bez zmian w {@link NetworkClient} zastąpiona widokiem JavaFX GUI lub kontrolerem bota.
 */
public interface GameView {

    void onWelcome(PieceColor assignedColor);

    void onInfo(String message);

    void onBoardUpdated(String serializedBoard);

    void onTurnChanged(PieceColor currentTurn);

    void onMoveConfirmed(PieceColor player, String moveNotation, String capturedNotation);

    void onError(String code, String message);

    void onOpponentLeft();

    void onDisconnected(String reason);
}
