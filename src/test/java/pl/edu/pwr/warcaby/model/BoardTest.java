package pl.edu.pwr.warcaby.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BoardTest {

    @Test
    void shouldPlaceMoveAndRemovePieceOnDarkSquares() {
        Board board = new Board();
        Position a3 = new Position(2, 0);
        Position b4 = new Position(3, 1);

        board.setPiece(a3, Piece.man(PieceColor.WHITE));
        assertEquals(1, board.countPieces(PieceColor.WHITE));
        assertTrue(board.getPiece(a3).isPresent());

        board.movePiece(a3, b4);
        assertTrue(board.getPiece(a3).isEmpty());
        assertTrue(board.getPiece(b4).isPresent());

        assertTrue(board.removePiece(b4).isPresent());
        assertEquals(0, board.countPieces(PieceColor.WHITE));
    }

    @Test
    void shouldRejectPlacingPieceOnLightSquare() {
        Board board = new Board();
        Position lightSquare = new Position(0, 1);

        assertThrows(IllegalArgumentException.class,
                () -> board.setPiece(lightSquare, Piece.man(PieceColor.WHITE)));
    }

    @Test
    void shouldRejectOutOfBoundsAccess() {
        Board board = new Board();
        assertThrows(IllegalArgumentException.class,
                () -> board.getField(new Position(-1, 0)));
    }
}
