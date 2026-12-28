package pl.edu.pwr.warcaby.bot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.engine.GameEngine;
import pl.edu.pwr.warcaby.engine.strategy.MovementStrategyRegistry;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.BoardFactory;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

class BotPlayerTest {

    @Test
    void shouldReturnEmptyWhenNoLegalMovesAvailable() {
        RandomBotMoveStrategy strategy = new RandomBotMoveStrategy(new Random(42L));
        Optional<Move> chosen = strategy.chooseMove(List.of(), new Board(), PieceColor.BLACK);
        assertTrue(chosen.isEmpty());
    }

    @Test
    void shouldExecuteFullMultiCaptureTurnAutomatically() {
        BoardFactory factory = () -> {
            Board board = new Board();
            board.setPiece(new Position(0, 0), Piece.man(PieceColor.WHITE)); // A1 (bot)
            board.setPiece(new Position(1, 1), Piece.man(PieceColor.BLACK)); // B2
            board.setPiece(new Position(3, 3), Piece.man(PieceColor.BLACK)); // D4
            board.setPiece(new Position(7, 7), Piece.man(PieceColor.BLACK)); // H8 (pozostaje)
            return board;
        };

        GameEngine engine = new GameEngine(factory, new MovementStrategyRegistry());
        engine.startGame();

        BotPlayer whiteBot = new BotPlayer(PieceColor.WHITE, new RandomBotMoveStrategy(new Random(1L)), 0L);
        int steps = whiteBot.playFullTurn(engine);

        assertEquals(2, steps);
        assertEquals(PieceColor.BLACK, engine.getCurrentTurn());
        assertEquals(1, engine.getBoard().countPieces(PieceColor.BLACK));
        assertTrue(engine.getBoard().getPiece(new Position(4, 4)).isPresent());
    }

    @Test
    void shouldPlayCompleteBotVsBotGameWithOnlyValidMoves() {
        GameEngine engine = new GameEngine();
        engine.startGame();

        BotPlayer whiteBot = new BotPlayer(PieceColor.WHITE, new RandomBotMoveStrategy(new Random(100L)), 0L);
        BotPlayer blackBot = new BotPlayer(PieceColor.BLACK, new RandomBotMoveStrategy(new Random(200L)), 0L);

        int maxTurns = 400;
        int turns = 0;
        while (!engine.isFinished() && turns < maxTurns) {
            BotPlayer active = engine.getCurrentTurn() == PieceColor.WHITE ? whiteBot : blackBot;
            int executed = active.playFullTurn(engine);
            assertTrue(executed > 0, "Aktywny bot powinien wykonać co najmniej 1 legalny krok");
            turns++;
        }

        assertTrue(turns > 0);
        if (engine.isFinished()) {
            assertFalse(whiteBot.playSingleStep(engine));
        }
    }
}
