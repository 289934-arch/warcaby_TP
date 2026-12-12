package pl.edu.pwr.warcaby.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.engine.strategy.MovementStrategyRegistry;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.BoardFactory;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

class GameEngineTest {

    @Test
    void shouldRejectMovesBeforeGameStartsAndAcceptAlternatingTurnsAfterStart() {
        GameEngine engine = new GameEngine();
        AtomicInteger startedEvents = new AtomicInteger();
        AtomicInteger moveEvents = new AtomicInteger();

        engine.addListener(new GameEventListener() {
            @Override
            public void onGameStarted(Board board, PieceColor currentTurn) {
                startedEvents.incrementAndGet();
            }

            @Override
            public void onMoveExecuted(PieceColor player, Move move, Position capturedPosition,
                                       Board board, PieceColor nextTurn) {
                moveEvents.incrementAndGet();
            }
        });

        Move firstWhite = new Move(new Position(2, 0), new Position(3, 1));
        MoveResult beforeStart = engine.makeMove(PieceColor.WHITE, firstWhite);
        assertFalse(beforeStart.isValid());
        assertEquals(ErrorCode.GAME_NOT_STARTED, beforeStart.getErrorCode().orElseThrow());

        engine.startGame();
        assertEquals("IN_PROGRESS", engine.getState().getName());
        assertEquals(1, startedEvents.get());
        assertThrows(IllegalStateException.class, engine::startGame);

        assertTrue(engine.makeMove(PieceColor.WHITE, firstWhite).isValid());
        assertEquals(PieceColor.BLACK, engine.getCurrentTurn());
        assertEquals(1, moveEvents.get());

        Move secondWhiteSameTurn = new Move(new Position(2, 2), new Position(3, 3));
        assertEquals(ErrorCode.NOT_YOUR_TURN,
                engine.makeMove(PieceColor.WHITE, secondWhiteSameTurn).getErrorCode().orElseThrow());

        Move firstBlack = new Move(new Position(5, 1), new Position(4, 2));
        assertTrue(engine.makeMove(PieceColor.BLACK, firstBlack).isValid());
        assertEquals(PieceColor.WHITE, engine.getCurrentTurn());
        assertEquals(2, moveEvents.get());
    }

    @Test
    void shouldRemoveCapturedPieceAndNotEnforceMandatoryCaptureInIterationOne() {
        BoardFactory customFactory = () -> {
            Board board = new Board();
            board.setPiece(new Position(3, 3), Piece.man(PieceColor.WHITE)); // D4
            board.setPiece(new Position(4, 4), Piece.man(PieceColor.BLACK)); // E5 (możliwe bicie D4-F6)
            board.setPiece(new Position(2, 0), Piece.man(PieceColor.WHITE)); // A3 (zwykły ruch A3-B4)
            return board;
        };

        GameEngine engine = new GameEngine(customFactory, new MovementStrategyRegistry());
        engine.startGame();

        // W Iteracji 1 brak przymusu bicia: Białe mogą wybrać zwykły ruch A3-B4 mimo dostępnego bicia D4-F6
        MoveResult simpleMove = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(2, 0), new Position(3, 1)));
        assertTrue(simpleMove.isValid());
        assertFalse(simpleMove.isCapture());

        // Czarne mogą zbić D4 w tył/do przodu (E5 -> C3, bicie D4)
        MoveResult captureMove = engine.makeMove(PieceColor.BLACK,
                new Move(new Position(4, 4), new Position(2, 2)));
        assertTrue(captureMove.isValid());
        assertTrue(captureMove.isCapture());
        assertEquals(new Position(3, 3), captureMove.getCapturedPosition().orElseThrow());
        assertTrue(engine.getBoard().getPiece(new Position(3, 3)).isEmpty());
        assertEquals(1, engine.getBoard().countPieces(PieceColor.WHITE));
    }

    @Test
    void shouldSupportBackwardCaptureByWhitePiece() {
        BoardFactory customFactory = () -> {
            Board board = new Board();
            board.setPiece(new Position(4, 4), Piece.man(PieceColor.WHITE)); // E5
            board.setPiece(new Position(3, 3), Piece.man(PieceColor.BLACK)); // D4
            return board;
        };

        GameEngine engine = new GameEngine(customFactory, new MovementStrategyRegistry());
        engine.startGame();

        MoveResult backwardCapture = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(4, 4), new Position(2, 2)));
        assertTrue(backwardCapture.isValid());
        assertTrue(backwardCapture.isCapture());
        assertEquals(new Position(3, 3), backwardCapture.getCapturedPosition().orElseThrow());
        assertEquals(0, engine.getBoard().countPieces(PieceColor.BLACK));
        assertTrue(engine.getBoard().getPiece(new Position(2, 2)).isPresent());
    }
}
