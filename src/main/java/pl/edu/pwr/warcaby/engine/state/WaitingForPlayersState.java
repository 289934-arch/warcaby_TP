package pl.edu.pwr.warcaby.engine.state;

import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.GameEngine;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Stan oczekiwania na dołączenie drugiego gracza. W tym stanie ruchy są odrzucane.
 */
public class WaitingForPlayersState implements GameState {

    @Override
    public String getName() {
        return "WAITING_FOR_PLAYERS";
    }

    @Override
    public void startGame(GameEngine engine) {
        engine.transitionTo(new InProgressState());
        engine.notifyGameStarted();
    }

    @Override
    public MoveResult handleMove(GameEngine engine, PieceColor player, Move move) {
        return MoveResult.failure(ErrorCode.GAME_NOT_STARTED,
                "Gra jeszcze się nie rozpoczęła — oczekiwanie na drugiego gracza.");
    }
}
