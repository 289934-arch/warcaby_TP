package pl.edu.pwr.warcaby.client;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.StandardBoardFactory;
import pl.edu.pwr.warcaby.protocol.BoardSerializer;

class ConsoleBoardRendererTest {

    @Test
    void shouldRenderBoardWithCoordinatesAndPieces() {
        Board board = new StandardBoardFactory().createInitialBoard();
        String serialized = BoardSerializer.serialize(board);
        ConsoleBoardRenderer renderer = new ConsoleBoardRenderer();

        String rendered = renderer.render(serialized);
        assertTrue(rendered.contains("A B C D E F G H"));
        assertTrue(rendered.contains("8 |"));
        assertTrue(rendered.contains("1 |"));
        assertTrue(rendered.contains("w"));
        assertTrue(rendered.contains("b"));
    }
}
