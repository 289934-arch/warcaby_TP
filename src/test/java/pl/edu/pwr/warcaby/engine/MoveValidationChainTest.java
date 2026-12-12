package pl.edu.pwr.warcaby.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.engine.strategy.MovementStrategyRegistry;
import pl.edu.pwr.warcaby.engine.validation.BoundsAndColorValidationHandler;
import pl.edu.pwr.warcaby.engine.validation.DestinationEmptyValidationHandler;
import pl.edu.pwr.warcaby.engine.validation.MoveValidationContext;
import pl.edu.pwr.warcaby.engine.validation.MoveValidationHandler;
import pl.edu.pwr.warcaby.engine.validation.MovementRuleValidationHandler;
import pl.edu.pwr.warcaby.engine.validation.PieceOwnershipValidationHandler;
import pl.edu.pwr.warcaby.engine.validation.TurnValidationHandler;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;
import pl.edu.pwr.warcaby.model.StandardBoardFactory;

class MoveValidationChainTest {
    private Board board;
    private MoveValidationHandler chain;

    @BeforeEach
    void setUp() {
        board = new StandardBoardFactory().createInitialBoard();
        chain = new TurnValidationHandler();
        chain.setNext(new BoundsAndColorValidationHandler())
                .setNext(new PieceOwnershipValidationHandler())
                .setNext(new DestinationEmptyValidationHandler())
                .setNext(new MovementRuleValidationHandler(new MovementStrategyRegistry()));
    }

    @Test
    void shouldPassValidInitialWhiteMove() {
        MoveValidationContext ctx = new MoveValidationContext(
                board, PieceColor.WHITE, PieceColor.WHITE,
                new Move(new Position(2, 0), new Position(3, 1)));
        assertTrue(chain.validate(ctx).isValid());
    }

    @Test
    void shouldRejectWrongTurn() {
        MoveValidationContext ctx = new MoveValidationContext(
                board, PieceColor.WHITE, PieceColor.BLACK,
                new Move(new Position(5, 1), new Position(4, 0)));
        MoveResult result = chain.validate(ctx);
        assertFalse(result.isValid());
        assertEquals(ErrorCode.NOT_YOUR_TURN, result.getErrorCode().orElseThrow());
    }

    @Test
    void shouldRejectOutOfBoundsAndLightSquare() {
        MoveValidationContext outCtx = new MoveValidationContext(
                board, PieceColor.WHITE, PieceColor.WHITE,
                new Move(new Position(2, 0), new Position(8, 1)));
        assertEquals(ErrorCode.OUT_OF_BOUNDS, chain.validate(outCtx).getErrorCode().orElseThrow());

        MoveValidationContext lightCtx = new MoveValidationContext(
                board, PieceColor.WHITE, PieceColor.WHITE,
                new Move(new Position(2, 0), new Position(3, 0)));
        assertEquals(ErrorCode.INVALID_FIELD_COLOR, chain.validate(lightCtx).getErrorCode().orElseThrow());
    }

    @Test
    void shouldRejectMissingPieceOpponentPieceAndOccupiedTarget() {
        MoveValidationContext emptyCtx = new MoveValidationContext(
                board, PieceColor.WHITE, PieceColor.WHITE,
                new Move(new Position(3, 1), new Position(4, 2)));
        assertEquals(ErrorCode.NO_PIECE_AT_SOURCE, chain.validate(emptyCtx).getErrorCode().orElseThrow());

        MoveValidationContext opponentCtx = new MoveValidationContext(
                board, PieceColor.WHITE, PieceColor.WHITE,
                new Move(new Position(5, 1), new Position(4, 0)));
        assertEquals(ErrorCode.NOT_YOUR_PIECE, chain.validate(opponentCtx).getErrorCode().orElseThrow());

        MoveValidationContext occupiedCtx = new MoveValidationContext(
                board, PieceColor.WHITE, PieceColor.WHITE,
                new Move(new Position(1, 1), new Position(2, 0)));
        assertEquals(ErrorCode.DESTINATION_OCCUPIED, chain.validate(occupiedCtx).getErrorCode().orElseThrow());
    }
}
