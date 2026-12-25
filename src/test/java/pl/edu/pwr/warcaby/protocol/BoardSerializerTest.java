package pl.edu.pwr.warcaby.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;
import pl.edu.pwr.warcaby.model.StandardBoardFactory;

class BoardSerializerTest {

    @Test
    void shouldSerializeStandardBoardTo64CharsAndConvertToGrid() {
        Board board = new StandardBoardFactory().createInitialBoard();
        String serialized = BoardSerializer.serialize(board);

        assertEquals(64, serialized.length());
        long whiteCount = serialized.chars().filter(c -> c == 'w').count();
        long blackCount = serialized.chars().filter(c -> c == 'b').count();
        assertEquals(12, whiteCount);
        assertEquals(12, blackCount);

        char[][] grid = BoardSerializer.toGrid(serialized);
        assertEquals('w', grid[2][0]); // A3
        assertEquals('.', grid[3][1]); // B4
        assertEquals('b', grid[5][1]); // B6
    }

    @Test
    void shouldSerializeWhiteAndBlackKingsAsUppercaseLetters() {
        Board board = new Board();
        board.setPiece(new Position(7, 1), Piece.king(PieceColor.WHITE)); // B8 -> 'W'
        board.setPiece(new Position(0, 6), Piece.king(PieceColor.BLACK)); // G1 -> 'B'
        board.setPiece(new Position(2, 2), Piece.man(PieceColor.WHITE));  // C3 -> 'w'

        String serialized = BoardSerializer.serialize(board);
        char[][] grid = BoardSerializer.toGrid(serialized);

        assertEquals('W', grid[7][1]);
        assertEquals('B', grid[0][6]);
        assertEquals('w', grid[2][2]);
    }

    @Test
    void shouldRejectInvalidSerializedLength() {
        assertThrows(IllegalArgumentException.class, () -> BoardSerializer.toGrid("too-short"));
    }
}
