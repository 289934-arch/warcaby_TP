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
import pl.edu.pwr.warcaby.model.PieceType;
import pl.edu.pwr.warcaby.model.Position;

class MultiCaptureAndMaxCaptureTest {

    @Test
    void shouldEnforceMultiCaptureKeepCapturedPiecesUntilSequenceEndsAndLockActivePiece() {
        BoardFactory factory = () -> {
            Board board = new Board();
            board.setPiece(new Position(0, 0), Piece.man(PieceColor.WHITE)); // A1
            board.setPiece(new Position(1, 1), Piece.man(PieceColor.BLACK)); // B2
            board.setPiece(new Position(3, 3), Piece.man(PieceColor.BLACK)); // D4
            board.setPiece(new Position(6, 0), Piece.man(PieceColor.BLACK)); // A7 (pozostaje na planszy)
            board.setPiece(new Position(0, 4), Piece.man(PieceColor.WHITE)); // E1 (inny pion białych)
            return board;
        };

        GameEngine engine = new GameEngine(factory, new MovementStrategyRegistry());
        engine.startGame();

        // Pierwszy skok: A1 -> C3 nad B2
        MoveResult step1 = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(0, 0), new Position(2, 2)));
        assertTrue(step1.isValid());
        assertTrue(step1.isMultiCaptureContinuation());
        assertEquals("MULTI_CAPTURE", engine.getState().getName());
        assertEquals(PieceColor.WHITE, engine.getCurrentTurn());

        // Zasada 5: zbity pion B2 nadal stoi na planszy do zakończenia całej sekwencji!
        assertTrue(engine.getBoard().getPiece(new Position(1, 1)).isPresent());

        // Próba ruchu innym pionem podczas bicia wielokrotnego musi zostać odrzucona
        MoveResult otherPiece = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(0, 4), new Position(1, 5)));
        assertFalse(otherPiece.isValid());
        assertEquals(ErrorCode.MULTI_CAPTURE_IN_PROGRESS, otherPiece.getErrorCode().orElseThrow());

        // Próba ponownego przeskoczenia nad już zbitym pionem B2 musi zostać odrzucona
        MoveResult repeatJump = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(2, 2), new Position(0, 0)));
        assertFalse(repeatJump.isValid());

        // Drugi skok: C3 -> E5 nad D4 — koniec sekwencji!
        MoveResult step2 = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(2, 2), new Position(4, 4)));
        assertTrue(step2.isValid());
        assertFalse(step2.isMultiCaptureContinuation());
        assertEquals("IN_PROGRESS", engine.getState().getName());
        assertEquals(PieceColor.BLACK, engine.getCurrentTurn());
        assertEquals(2, step2.getCapturedPositions().size());

        // Teraz oba zbite piony (B2 i D4) zostały zdjęte z planszy
        assertTrue(engine.getBoard().getPiece(new Position(1, 1)).isEmpty());
        assertTrue(engine.getBoard().getPiece(new Position(3, 3)).isEmpty());
    }

    @Test
    void shouldRequireMaximumCapturePathAcrossAllPieces() {
        BoardFactory factory = () -> {
            Board board = new Board();
            // Pion 1 (A1) może zbić 2 piony: A1->C3 (B2) -> E5 (D4)
            board.setPiece(new Position(0, 0), Piece.man(PieceColor.WHITE)); // A1
            board.setPiece(new Position(1, 1), Piece.man(PieceColor.BLACK)); // B2
            board.setPiece(new Position(3, 3), Piece.man(PieceColor.BLACK)); // D4
            // Pion 2 (A5) może zbić tylko 1 pion: A5->C7 (B6)
            board.setPiece(new Position(4, 0), Piece.man(PieceColor.WHITE)); // A5
            board.setPiece(new Position(5, 1), Piece.man(PieceColor.BLACK)); // B6
            return board;
        };

        GameEngine engine = new GameEngine(factory, new MovementStrategyRegistry());
        engine.startGame();

        // Zasada 6: bicie o długości 1 (A5-C7) musi być odrzucone na rzecz bicia o długości 2 (A1-C3)
        MoveResult shorterCapture = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(4, 0), new Position(6, 2)));
        assertFalse(shorterCapture.isValid());
        assertEquals(ErrorCode.MAX_CAPTURE_REQUIRED, shorterCapture.getErrorCode().orElseThrow());

        // Legalny ruch powinien być tylko jeden: A1-C3
        assertEquals(1, engine.getLegalMoves(PieceColor.WHITE).size());
        assertEquals(new Move(new Position(0, 0), new Position(2, 2)),
                engine.getLegalMoves(PieceColor.WHITE).get(0));
    }

    @Test
    void shouldNotPromoteManWhenOnlyPassingThroughPromotionRowMidMultiCapture() {
        BoardFactory factory = () -> {
            Board board = new Board();
            board.setPiece(new Position(5, 1), Piece.man(PieceColor.WHITE)); // B6
            board.setPiece(new Position(6, 2), Piece.man(PieceColor.BLACK)); // C7 -> skok na D8 (rząd promocji!)
            board.setPiece(new Position(6, 4), Piece.man(PieceColor.BLACK)); // E7 -> dalszy skok D8->F6!
            board.setPiece(new Position(0, 6), Piece.man(PieceColor.BLACK)); // G1 (dodatkowy pion czarnych)
            return board;
        };

        GameEngine engine = new GameEngine(factory, new MovementStrategyRegistry());
        engine.startGame();

        // Skok 1: B6 -> D8 (wchodzi na linię przemiany, ale ma dalsze bicie D8 -> F6!)
        MoveResult step1 = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(5, 1), new Position(7, 3)));
        assertTrue(step1.isValid());
        assertTrue(step1.isMultiCaptureContinuation());
        assertFalse(step1.isPromoted());
        assertEquals(PieceType.MAN, engine.getBoard().getPiece(new Position(7, 3)).orElseThrow().getType());

        // Skok 2: D8 -> F6 (kończy poza linią przemiany — pozostaje zwykłym pionem zgodnie z zasadą 7!)
        MoveResult step2 = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(7, 3), new Position(5, 5)));
        assertTrue(step2.isValid());
        assertFalse(step2.isPromoted());
        assertEquals(PieceType.MAN, engine.getBoard().getPiece(new Position(5, 5)).orElseThrow().getType());
    }

    @Test
    void shouldPromoteManWhenEndingMoveOnPromotionRow() {
        BoardFactory factory = () -> {
            Board board = new Board();
            board.setPiece(new Position(6, 0), Piece.man(PieceColor.WHITE)); // A7
            board.setPiece(new Position(1, 7), Piece.man(PieceColor.BLACK)); // H2
            return board;
        };

        GameEngine engine = new GameEngine(factory, new MovementStrategyRegistry());
        engine.startGame();

        MoveResult whitePromotion = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(6, 0), new Position(7, 1))); // A7-B8
        assertTrue(whitePromotion.isValid());
        assertTrue(whitePromotion.isPromoted());
        assertEquals(PieceType.KING, engine.getBoard().getPiece(new Position(7, 1)).orElseThrow().getType());

        MoveResult blackPromotion = engine.makeMove(PieceColor.BLACK,
                new Move(new Position(1, 7), new Position(0, 6))); // H2-G1
        assertTrue(blackPromotion.isValid());
        assertTrue(blackPromotion.isPromoted());
        assertEquals(PieceType.KING, engine.getBoard().getPiece(new Position(0, 6)).orElseThrow().getType());
    }

    @Test
    void shouldForceKingToLandOnSquareEnablingSecondCapture() {
        BoardFactory factory = () -> {
            Board board = new Board();
            board.setPiece(new Position(0, 0), Piece.king(PieceColor.WHITE)); // A1 (damka)
            board.setPiece(new Position(2, 2), Piece.man(PieceColor.BLACK));  // C3
            board.setPiece(new Position(5, 3), Piece.man(PieceColor.BLACK));  // D6 (możliwe 2. bicie z E5 -> C7/B8)
            board.setPiece(new Position(7, 7), Piece.man(PieceColor.BLACK));  // H8 (niezależny pion)
            return board;
        };

        GameEngine engine = new GameEngine(factory, new MovementStrategyRegistry());
        engine.startGame();

        // Lądowanie na D4 (3,3) nie daje 2. bicia, natomiast E5 (4,4) pozwala zbić D6 -> MAX_CAPTURE_REQUIRED!
        MoveResult subOptimalLanding = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(0, 0), new Position(3, 3)));
        assertFalse(subOptimalLanding.isValid());
        assertEquals(ErrorCode.MAX_CAPTURE_REQUIRED, subOptimalLanding.getErrorCode().orElseThrow());

        MoveResult optimalLanding = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(0, 0), new Position(4, 4))); // A1 -> E5
        assertTrue(optimalLanding.isValid());
        assertTrue(optimalLanding.isMultiCaptureContinuation());

        MoveResult secondJump = engine.makeMove(PieceColor.WHITE,
                new Move(new Position(4, 4), new Position(6, 2))); // E5 -> C7 nad D6
        assertTrue(secondJump.isValid());
        assertFalse(secondJump.isMultiCaptureContinuation());
        assertTrue(engine.getBoard().getPiece(new Position(2, 2)).isEmpty());
        assertTrue(engine.getBoard().getPiece(new Position(5, 3)).isEmpty());
    }
}
