package pl.edu.pwr.warcaby.engine.state;

import java.util.List;
import pl.edu.pwr.warcaby.engine.GameEngine;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Wzorzec State — reprezentuje bieżący stan cyklu życia partii:
 * WaitingForPlayersState -> InProgressState <-> MultiCaptureState -> FinishedState.
 */
public interface GameState {

    String getName();

    void startGame(GameEngine engine);

    MoveResult handleMove(GameEngine engine, PieceColor player, Move move);

    MoveResult handleResign(GameEngine engine, PieceColor player);

    List<Move> getLegalMoves(GameEngine engine, PieceColor player);
}
