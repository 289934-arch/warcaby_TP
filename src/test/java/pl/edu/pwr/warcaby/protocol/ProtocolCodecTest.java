package pl.edu.pwr.warcaby.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

class ProtocolCodecTest {

    @Test
    void shouldEncodeAndDecodeMessagesRoundTrip() {
        ProtocolMessage moveMsg = ProtocolMessage.move("A3-B4");
        String encodedMove = ProtocolCodec.encode(moveMsg);
        assertEquals("MOVE A3-B4", encodedMove);
        assertEquals(moveMsg, ProtocolCodec.decode(encodedMove));

        ProtocolMessage quitMsg = ProtocolMessage.quit();
        assertEquals("QUIT", ProtocolCodec.encode(quitMsg));
        assertEquals(quitMsg, ProtocolCodec.decode("quit"));

        ProtocolMessage captureMsg = ProtocolMessage.moveOk(
                PieceColor.WHITE,
                new Move(new Position(3, 1), new Position(5, 3)),
                new Position(4, 2));
        assertEquals("MOVE_OK WHITE B4-D6 CAPTURED C5", ProtocolCodec.encode(captureMsg));

        ProtocolMessage errMsg = ProtocolMessage.error("NOT_YOUR_TURN", "To nie Twoja tura.");
        assertEquals("ERROR NOT_YOUR_TURN To nie Twoja tura.", ProtocolCodec.encode(errMsg));
    }

    @Test
    void shouldRejectBlankOrUnknownCommand() {
        assertThrows(IllegalArgumentException.class, () -> ProtocolCodec.decode("   "));
        assertThrows(IllegalArgumentException.class, () -> ProtocolCodec.decode("UNKNOWN_CMD 123"));
    }
}
