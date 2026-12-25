package pl.edu.pwr.warcaby.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.engine.GameEndReason;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

class ProtocolCodecTest {

    @Test
    void shouldEncodeAndDecodeMessagesRoundTrip() {
        ProtocolMessage joinMsg = ProtocolMessage.joinBot(PieceColor.BLACK);
        assertEquals("JOIN BOT BLACK", ProtocolCodec.encode(joinMsg));
        assertEquals(joinMsg, ProtocolCodec.decode("JOIN BOT BLACK"));

        ProtocolMessage moveMsg = ProtocolMessage.move("A3-B4");
        String encodedMove = ProtocolCodec.encode(moveMsg);
        assertEquals("MOVE A3-B4", encodedMove);
        assertEquals(moveMsg, ProtocolCodec.decode(encodedMove));

        ProtocolMessage resignMsg = ProtocolMessage.resign();
        assertEquals("RESIGN", ProtocolCodec.encode(resignMsg));
        assertEquals(resignMsg, ProtocolCodec.decode("resign"));

        ProtocolMessage quitMsg = ProtocolMessage.quit();
        assertEquals("QUIT", ProtocolCodec.encode(quitMsg));
        assertEquals(quitMsg, ProtocolCodec.decode("quit"));

        ProtocolMessage captureMsg = ProtocolMessage.moveOk(
                PieceColor.WHITE,
                new Move(new Position(3, 1), new Position(5, 3)),
                new Position(4, 2));
        assertEquals("MOVE_OK WHITE B4-D6 CAPTURED C5", ProtocolCodec.encode(captureMsg));

        ProtocolMessage winMsg = ProtocolMessage.gameOver(
                GameOutcome.win(PieceColor.WHITE, GameEndReason.RESIGNATION));
        assertEquals("GAME_OVER WIN RESIGNATION WHITE", ProtocolCodec.encode(winMsg));
        assertEquals(GameOutcome.win(PieceColor.WHITE, GameEndReason.RESIGNATION),
                ProtocolMessage.parseGameOver(winMsg.getPayload()));

        ProtocolMessage drawMsg = ProtocolMessage.gameOver(
                GameOutcome.draw(GameEndReason.THREEFOLD_REPETITION));
        assertEquals("GAME_OVER DRAW THREEFOLD_REPETITION", ProtocolCodec.encode(drawMsg));
        assertEquals(GameOutcome.draw(GameEndReason.THREEFOLD_REPETITION),
                ProtocolMessage.parseGameOver(drawMsg.getPayload()));

        ProtocolMessage errMsg = ProtocolMessage.error("NOT_YOUR_TURN", "To nie Twoja tura.");
        assertEquals("ERROR NOT_YOUR_TURN To nie Twoja tura.", ProtocolCodec.encode(errMsg));
    }

    @Test
    void shouldRejectBlankOrUnknownCommand() {
        assertThrows(IllegalArgumentException.class, () -> ProtocolCodec.decode("   "));
        assertThrows(IllegalArgumentException.class, () -> ProtocolCodec.decode("UNKNOWN_CMD 123"));
    }
}
