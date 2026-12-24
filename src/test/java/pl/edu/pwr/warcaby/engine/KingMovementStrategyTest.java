package pl.edu.pwr.warcaby.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.engine.strategy.CaptureStep;
import pl.edu.pwr.warcaby.engine.strategy.KingMovementStrategy;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

class KingMovementStrategyTest {
    private final KingMovementStrategy strategy = new KingMovementStrategy();

    @Test
    void shouldAllowLongDiagonalMovementInAllDirections() {
        Board board = new Board();
        Piece whiteKing = Piece.king(PieceColor.WHITE);
        board.setPiece(new Position(3, 3), whiteKing); // D4

        assertTrue(strategy.validateMove(board, whiteKing,
                new Move(new Position(3, 3), new Position(6, 6))).isValid());
        assertTrue(strategy.validateMove(board, whiteKing,
                new Move(new Position(3, 3), new Position(0, 0))).isValid());
        assertTrue(strategy.validateMove(board, whiteKing,
                new Move(new Position(3, 3), new Position(5, 1))).isValid());
        assertTrue(strategy.validateMove(board, whiteKing,
                new Move(new Position(3, 3), new Position(1, 5))).isValid());

        List<Move> generated = strategy.generateSimpleMoves(board, new Position(3, 3), whiteKing);
        assertEquals(13, generated.size());
    }

    @Test
    void shouldAllowLongRangeCaptureAndMultipleLandingSquares() {
        Board board = new Board();
        Piece whiteKing = Piece.king(PieceColor.WHITE);
        board.setPiece(new Position(1, 1), whiteKing); // B2
        board.setPiece(new Position(4, 4), Piece.man(PieceColor.BLACK)); // E5

        MoveResult landF6 = strategy.validateMove(board, whiteKing,
                new Move(new Position(1, 1), new Position(5, 5)));
        assertTrue(landF6.isValid());
        assertEquals(new Position(4, 4), landF6.getCapturedPosition().orElseThrow());

        MoveResult landH8 = strategy.validateMove(board, whiteKing,
                new Move(new Position(1, 1), new Position(7, 7)));
        assertTrue(landH8.isValid());
        assertEquals(new Position(4, 4), landH8.getCapturedPosition().orElseThrow());

        List<CaptureStep> steps = strategy.generateCaptureSteps(board, new Position(1, 1), whiteKing, Set.of());
        assertEquals(3, steps.size()); // F6, G7, H8
    }

    @Test
    void shouldRejectJumpingOverFriendlyPieceOrTwoEnemiesInOneHop() {
        Board board = new Board();
        Piece whiteKing = Piece.king(PieceColor.WHITE);
        board.setPiece(new Position(0, 0), whiteKing); // A1
        board.setPiece(new Position(2, 2), Piece.man(PieceColor.WHITE)); // C3 (własny)

        MoveResult overOwn = strategy.validateMove(board, whiteKing,
                new Move(new Position(0, 0), new Position(4, 4)));
        assertFalse(overOwn.isValid());
        assertEquals(ErrorCode.INVALID_MOVE, overOwn.getErrorCode().orElseThrow());

        Board boardTwoEnemies = new Board();
        boardTwoEnemies.setPiece(new Position(0, 0), whiteKing);
        boardTwoEnemies.setPiece(new Position(2, 2), Piece.man(PieceColor.BLACK));
        boardTwoEnemies.setPiece(new Position(4, 4), Piece.man(PieceColor.BLACK));

        MoveResult overTwo = strategy.validateMove(boardTwoEnemies, whiteKing,
                new Move(new Position(0, 0), new Position(6, 6)));
        assertFalse(overTwo.isValid());
        assertEquals(ErrorCode.INVALID_MOVE, overTwo.getErrorCode().orElseThrow());
    }
}
