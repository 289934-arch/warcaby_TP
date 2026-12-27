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

class GameEngineEdgeCaseTest {

    @Test
    void shouldRejectCaptureWhenLandingSquareIsOccupied() {
        BoardFactory factory = () -> {
            Board board = new Board();
            board.setPiece(new Position(2, 2), Piece.man(PieceColor.WHITE)); // C3
            board.setPiece(new Position(3, 3), Piece.man(PieceColor.BLACK)); // D4
            board.setPiece(new Position(4, 4), Piece.man(PieceColor.BLACK)); // E5 zajęte
            return board;
        };

        GameEngine engine = new GameEngine(factory, new MovementStrategyRegistry());
        engine.startGame();

        MoveResult result = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(2, 2), new Position(4, 4)));
        assertFalse(result.isValid());
        assertEquals(ErrorCode.DESTINATION_OCCUPIED, result.getErrorCode().orElseThrow());
        assertEquals(PieceColor.WHITE, engine.getCurrentTurn());
    }

    @Test
    void shouldAllowBlackBackwardCaptureOverWhite() {
        BoardFactory factory = () -> {
            Board board = new Board();
            board.setPiece(new Position(0, 0), Piece.man(PieceColor.WHITE)); // A1 (blokuje bicie D4->B2 przez B2? Nie — B2 blokuje D4->B2)
            board.setPiece(new Position(1, 1), Piece.man(PieceColor.WHITE)); // B2 (blokuje ewentualne bicie białych D4-B2)
            board.setPiece(new Position(2, 2), Piece.man(PieceColor.BLACK)); // C3
            board.setPiece(new Position(3, 3), Piece.man(PieceColor.WHITE)); // D4
            board.setPiece(new Position(4, 0), Piece.man(PieceColor.WHITE)); // A5 (wykona zwykły ruch A5-B6)
            return board;
        };

        GameEngine engine = new GameEngine(factory, new MovementStrategyRegistry());
        engine.startGame();

        assertTrue(engine.makeMove(PieceColor.WHITE, new Move(new Position(4, 0), new Position(5, 1))).isValid());

        // Czarne biją do tyłu (C3 -> E5 nad D4)
        MoveResult capture = engine.makeMove(PieceColor.BLACK,
                new Move(new Position(2, 2), new Position(4, 4)));
        assertTrue(capture.isValid());
        assertTrue(capture.isCapture());
        assertEquals(new Position(3, 3), capture.getCapturedPosition().orElseThrow());
        assertTrue(engine.getBoard().getPiece(new Position(3, 3)).isEmpty());
        assertEquals(PieceColor.WHITE, engine.getCurrentTurn());
    }

    @Test
    void shouldNotAlterBoardOrTurnAfterInvalidMove() {
        GameEngine engine = new GameEngine();
        engine.startGame();

        MoveResult invalidDiagonal = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(2, 0), new Position(4, 2)));
        assertFalse(invalidDiagonal.isValid());
        assertEquals(ErrorCode.INVALID_MOVE, invalidDiagonal.getErrorCode().orElseThrow());
        assertEquals(PieceColor.WHITE, engine.getCurrentTurn());
        assertTrue(engine.getBoard().getPiece(new Position(2, 0)).isPresent());
        assertTrue(engine.getBoard().getPiece(new Position(4, 2)).isEmpty());
    }
}
