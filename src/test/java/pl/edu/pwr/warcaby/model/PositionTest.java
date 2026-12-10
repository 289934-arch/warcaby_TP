package pl.edu.pwr.warcaby.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PositionTest {

    @Test
    void shouldValidateBoardBoundsAndDarkSquares() {
        Position a1 = new Position(0, 0);
        Position a3 = new Position(2, 0);
        Position b4 = new Position(3, 1);
        Position b1 = new Position(0, 1);
        Position outOfBounds = new Position(8, 0);

        assertTrue(a1.isValid());
        assertTrue(a1.isDarkSquare());
        assertEquals("A1", a1.toNotation());

        assertTrue(a3.isDarkSquare());
        assertEquals("A3", a3.toNotation());

        assertTrue(b4.isDarkSquare());
        assertEquals("B4", b4.toNotation());

        assertTrue(b1.isValid());
        assertFalse(b1.isDarkSquare());

        assertFalse(outOfBounds.isValid());
        assertFalse(outOfBounds.isDarkSquare());
    }

    @Test
    void shouldSupportEqualityAndMoveNotation() {
        Position from = new Position(2, 0);
        Position to = new Position(3, 1);
        Move move1 = new Move(from, to);
        Move move2 = new Move(new Position(2, 0), new Position(3, 1));

        assertEquals(move1, move2);
        assertEquals(move1.hashCode(), move2.hashCode());
        assertEquals("A3-B4", move1.toNotation());
    }
}
