package pl.edu.pwr.warcaby.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.model.Board;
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
    void shouldRejectInvalidSerializedLength() {
        assertThrows(IllegalArgumentException.class, () -> BoardSerializer.toGrid("too-short"));
    }
}
