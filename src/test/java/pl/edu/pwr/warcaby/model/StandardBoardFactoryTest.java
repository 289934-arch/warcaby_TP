package pl.edu.pwr.warcaby.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StandardBoardFactoryTest {

    @Test
    void shouldCreateStandardBoardWithTwelvePiecesPerPlayerOnDarkSquares() {
        BoardFactory factory = new StandardBoardFactory();
        Board board = factory.createInitialBoard();

        assertEquals(12, board.countPieces(PieceColor.WHITE));
        assertEquals(12, board.countPieces(PieceColor.BLACK));

        int darkCount = 0;
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Field field = board.getField(new Position(row, col));
                if (field.isDark()) {
                    darkCount++;
                } else {
                    assertTrue(field.isEmpty(), "Jasne pole musi być puste: " + field.getPosition());
                }
            }
        }
        assertEquals(32, darkCount);

        assertEquals(Piece.man(PieceColor.WHITE), board.getPiece(new Position(2, 0)).orElseThrow());
        assertTrue(board.getPiece(new Position(3, 1)).isEmpty());
        assertEquals(Piece.man(PieceColor.BLACK), board.getPiece(new Position(5, 1)).orElseThrow());
    }
}
