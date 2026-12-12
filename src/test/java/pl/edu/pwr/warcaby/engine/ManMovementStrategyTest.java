package pl.edu.pwr.warcaby.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.engine.strategy.ManMovementStrategy;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

class ManMovementStrategyTest {
    private final ManMovementStrategy strategy = new ManMovementStrategy();

    @Test
    void shouldAllowForwardDiagonalStepForWhiteAndBlack() {
        Board board = new Board();
        Piece white = Piece.man(PieceColor.WHITE);
        Piece black = Piece.man(PieceColor.BLACK);

        MoveResult whiteMove = strategy.validateMove(board, white,
                new Move(new Position(2, 0), new Position(3, 1)));
        assertTrue(whiteMove.isValid());
        assertFalse(whiteMove.isCapture());

        MoveResult blackMove = strategy.validateMove(board, black,
                new Move(new Position(5, 1), new Position(4, 0)));
        assertTrue(blackMove.isValid());
        assertFalse(blackMove.isCapture());
    }

    @Test
    void shouldRejectBackwardSimpleStep() {
        Board board = new Board();
        Piece white = Piece.man(PieceColor.WHITE);

        MoveResult result = strategy.validateMove(board, white,
                new Move(new Position(3, 1), new Position(2, 0)));
        assertFalse(result.isValid());
        assertEquals(ErrorCode.INVALID_MOVE, result.getErrorCode().orElseThrow());
    }

    @Test
    void shouldAllowForwardAndBackwardSingleCaptureOverOpponent() {
        Board board = new Board();
        Position c3 = new Position(2, 2);
        Position d4 = new Position(3, 3);
        Position e5 = new Position(4, 4);
        Position b2 = new Position(1, 1);
        Position a1 = new Position(0, 0);

        board.setPiece(c3, Piece.man(PieceColor.WHITE));
        board.setPiece(d4, Piece.man(PieceColor.BLACK));
        board.setPiece(b2, Piece.man(PieceColor.BLACK));

        MoveResult forwardCapture = strategy.validateMove(board, Piece.man(PieceColor.WHITE), new Move(c3, e5));
        assertTrue(forwardCapture.isValid());
        assertTrue(forwardCapture.isCapture());
        assertEquals(d4, forwardCapture.getCapturedPosition().orElseThrow());

        MoveResult backwardCapture = strategy.validateMove(board, Piece.man(PieceColor.WHITE), new Move(c3, a1));
        assertTrue(backwardCapture.isValid());
        assertTrue(backwardCapture.isCapture());
        assertEquals(b2, backwardCapture.getCapturedPosition().orElseThrow());
    }

    @Test
    void shouldRejectJumpOverEmptySquareOrOwnPiece() {
        Board board = new Board();
        Position c3 = new Position(2, 2);
        Position d4 = new Position(3, 3);
        Position e5 = new Position(4, 4);

        board.setPiece(c3, Piece.man(PieceColor.WHITE));

        MoveResult emptyJump = strategy.validateMove(board, Piece.man(PieceColor.WHITE), new Move(c3, e5));
        assertFalse(emptyJump.isValid());

        board.setPiece(d4, Piece.man(PieceColor.WHITE));
        MoveResult ownPieceJump = strategy.validateMove(board, Piece.man(PieceColor.WHITE), new Move(c3, e5));
        assertFalse(ownPieceJump.isValid());
    }
}
