package pl.edu.pwr.warcaby.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.engine.strategy.MovementStrategyRegistry;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.BoardFactory;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

class EndGameAndDrawRulesTest {

    @Test
    void shouldDeclareVictoryWhenOpponentHasNoLegalMoves() {
        BoardFactory factory = () -> {
            Board board = new Board();
            // Czarny pion na A1 nie ma ruchu, ale tutaj zablokujemy czarnego piona na H2:
            board.setPiece(new Position(1, 7), Piece.man(PieceColor.BLACK)); // H2 -> może iść tylko na G1 (0,6)
            board.setPiece(new Position(0, 6), Piece.man(PieceColor.WHITE)); // G1 zajęte przez białego
            board.setPiece(new Position(2, 6), Piece.man(PieceColor.WHITE)); // G3
            board.setPiece(new Position(2, 4), Piece.man(PieceColor.WHITE)); // E3 -> ruszy na F4 (nie blokuje nic więcej, a H2 jest w pełni zablokowany)
            return board;
        };

        GameEngine engine = new GameEngine(factory, new MovementStrategyRegistry());
        engine.startGame();

        // Białe wykonują ruch E3-F4 -> teraz kolej Czarnych, których jedyny pion H2 nie ma legalnego ruchu
        MoveResult result = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(2, 4), new Position(3, 5)));
        assertTrue(result.isValid());
        assertTrue(engine.isFinished());
        assertEquals("FINISHED", engine.getState().getName());
        assertEquals(GameOutcome.win(PieceColor.WHITE, GameEndReason.NO_LEGAL_MOVES),
                engine.getOutcome().orElseThrow());
    }

    @Test
    void shouldHandleResignationAndRejectSubsequentMoves() {
        GameEngine engine = new GameEngine();
        assertEquals(ErrorCode.GAME_NOT_STARTED,
                engine.resign(PieceColor.WHITE).getErrorCode().orElseThrow());

        engine.startGame();
        MoveResult resignResult = engine.resign(PieceColor.BLACK);
        assertTrue(resignResult.isValid());
        assertTrue(engine.isFinished());
        assertEquals(GameOutcome.win(PieceColor.WHITE, GameEndReason.RESIGNATION),
                engine.getOutcome().orElseThrow());

        MoveResult moveAfterFinish = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(2, 0), new Position(3, 1)));
        assertFalse(moveAfterFinish.isValid());
        assertEquals(ErrorCode.GAME_FINISHED, moveAfterFinish.getErrorCode().orElseThrow());

        assertEquals(ErrorCode.GAME_FINISHED,
                engine.resign(PieceColor.WHITE).getErrorCode().orElseThrow());
    }

    @Test
    void shouldDeclareDrawAfterThreefoldPositionRepetition() {
        BoardFactory factory = () -> {
            Board board = new Board();
            board.setPiece(new Position(0, 0), Piece.king(PieceColor.WHITE)); // A1
            board.setPiece(new Position(7, 5), Piece.king(PieceColor.BLACK)); // F8 (inna przekątna — brak bić)
            return board;
        };

        GameEngine engine = new GameEngine(factory, new MovementStrategyRegistry());
        engine.startGame(); // 1. wystąpienie układu startowego (WHITE na ruchu)

        for (int cycle = 0; cycle < 2; cycle++) {
            assertTrue(engine.makeMove(PieceColor.WHITE, new Move(new Position(0, 0), new Position(1, 1))).isValid());
            assertTrue(engine.makeMove(PieceColor.BLACK, new Move(new Position(7, 5), new Position(6, 4))).isValid());
            assertTrue(engine.makeMove(PieceColor.WHITE, new Move(new Position(1, 1), new Position(0, 0))).isValid());
            assertTrue(engine.makeMove(PieceColor.BLACK, new Move(new Position(6, 4), new Position(7, 5))).isValid());
        }

        assertTrue(engine.isFinished());
        assertTrue(engine.getOutcome().orElseThrow().isDraw());
        assertEquals(GameEndReason.THREEFOLD_REPETITION, engine.getOutcome().orElseThrow().getReason());
    }

    @Test
    void shouldDeclareDrawAfterFifteenConsecutiveKingOnlyFullMoves() {
        BoardFactory factory = () -> {
            Board board = new Board();
            board.setPiece(new Position(0, 0), Piece.king(PieceColor.WHITE)); // A1 (row+col <= 2)
            board.setPiece(new Position(7, 3), Piece.king(PieceColor.BLACK)); // D8 (row-col == 4)
            return board;
        };

        GameEngine engine = new GameEngine(factory, new MovementStrategyRegistry());
        engine.startGame();

        // Damka biała porusza się wyłącznie po trójce {A1, B2, C1}, czarna po {D8, C7, B6, A5}.
        // Przekątne obu zbiorów są całkowicie rozłączne (brak bić) i żadna konfiguracja nie powtarza się 3 razy.
        Position[] whitePath = {
            new Position(1, 1), new Position(0, 2), new Position(1, 1), new Position(0, 0),
            new Position(1, 1), new Position(0, 2), new Position(1, 1), new Position(0, 0),
            new Position(1, 1), new Position(0, 2), new Position(1, 1), new Position(0, 0),
            new Position(1, 1), new Position(0, 2), new Position(1, 1)
        };
        Position[] blackPath = {
            new Position(6, 2), new Position(5, 1), new Position(4, 0), new Position(6, 2),
            new Position(7, 3), new Position(4, 0), new Position(5, 1), new Position(4, 0),
            new Position(5, 1), new Position(7, 3), new Position(6, 2), new Position(5, 1),
            new Position(4, 0), new Position(6, 2), new Position(7, 3)
        };

        Position whitePos = new Position(0, 0);
        Position blackPos = new Position(7, 3);

        for (int i = 0; i < 15; i++) {
            assertFalse(engine.isFinished(), "Gra nie powinna zakończyć się przed 15. pełnym ruchem (i=" + i + ")");
            assertTrue(engine.makeMove(PieceColor.WHITE, new Move(whitePos, whitePath[i])).isValid(),
                    "Niepoprawny ruch białej damki w kroku " + i + ": " + whitePos + "->" + whitePath[i]);
            whitePos = whitePath[i];

            assertFalse(engine.isFinished());
            assertTrue(engine.makeMove(PieceColor.BLACK, new Move(blackPos, blackPath[i])).isValid(),
                    "Niepoprawny ruch czarnej damki w kroku " + i + ": " + blackPos + "->" + blackPath[i]);
            blackPos = blackPath[i];
        }

        assertTrue(engine.isFinished());
        assertTrue(engine.getOutcome().orElseThrow().isDraw());
        assertEquals(GameEndReason.FIFTEEN_KING_MOVES_DRAW, engine.getOutcome().orElseThrow().getReason());
    }
}
