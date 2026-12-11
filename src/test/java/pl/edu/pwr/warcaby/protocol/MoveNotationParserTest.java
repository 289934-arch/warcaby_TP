package pl.edu.pwr.warcaby.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Position;

class MoveNotationParserTest {

    @Test
    void shouldParseValidPositionsAndMovesCaseInsensitively() {
        assertEquals(new Position(2, 0), MoveNotationParser.parsePosition("A3"));
        assertEquals(new Position(3, 1), MoveNotationParser.parsePosition("b4"));

        Move move = MoveNotationParser.parseMove("a3-b4");
        assertEquals(new Position(2, 0), move.getFrom());
        assertEquals(new Position(3, 1), move.getTo());

        Move spaceSeparated = MoveNotationParser.parseMove("  C3   D4  ");
        assertEquals("C3-D4", spaceSeparated.toNotation());
    }

    @Test
    void shouldRejectInvalidMoveSyntax() {
        assertThrows(IllegalArgumentException.class, () -> MoveNotationParser.parseMove(""));
        assertThrows(IllegalArgumentException.class, () -> MoveNotationParser.parseMove("A3"));
        assertThrows(IllegalArgumentException.class, () -> MoveNotationParser.parseMove("I3-B4"));
        assertThrows(IllegalArgumentException.class, () -> MoveNotationParser.parseMove("A9-B4"));
        assertThrows(IllegalArgumentException.class, () -> MoveNotationParser.parseMove("A3-B4-C5"));
    }
}
