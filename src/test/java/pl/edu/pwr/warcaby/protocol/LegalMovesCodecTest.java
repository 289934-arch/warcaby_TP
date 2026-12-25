package pl.edu.pwr.warcaby.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Position;

class LegalMovesCodecTest {

    @Test
    void shouldEncodeAndDecodeLegalMovesGroupedBySource() {
        List<Move> moves = List.of(
                new Move(new Position(2, 2), new Position(3, 3)), // C3-D4
                new Move(new Position(2, 2), new Position(3, 1)), // C3-B4
                new Move(new Position(2, 0), new Position(3, 1))  // A3-B4
        );

        String encoded = LegalMovesCodec.encode(moves);
        assertEquals("A3:B4;C3:B4,D4", encoded);

        Map<Position, List<Position>> decoded = LegalMovesCodec.decode(encoded);
        assertEquals(2, decoded.size());
        assertEquals(List.of(new Position(3, 1)), decoded.get(new Position(2, 0)));
        assertEquals(List.of(new Position(3, 1), new Position(3, 3)), decoded.get(new Position(2, 2)));
    }

    @Test
    void shouldHandleEmptyPayloadAndRejectMalformedEntries() {
        assertEquals("", LegalMovesCodec.encode(List.of()));
        assertTrue(LegalMovesCodec.decode("").isEmpty());
        assertTrue(LegalMovesCodec.decode("   ").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> LegalMovesCodec.decode("INVALID_ENTRY"));
    }
}
