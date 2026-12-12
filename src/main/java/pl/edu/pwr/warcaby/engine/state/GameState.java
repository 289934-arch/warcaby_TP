package pl.edu.pwr.warcaby.engine.state;

import pl.edu.pwr.warcaby.engine.GameEngine;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Wzorzec State — reprezentuje bieżący stan cyklu życia partii.
 * W Iteracji 2 zostanie rozszerzony o stany MultiCaptureState i FinishedState.
 */
public interface GameState {

    String getName();

    void startGame(GameEngine engine);

    MoveResult handleMove(GameEngine engine, PieceColor player, Move move);
}
