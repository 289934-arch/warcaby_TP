package pl.edu.pwr.warcaby.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.engine.GameEndReason;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;
import pl.edu.pwr.warcaby.model.StandardBoardFactory;
import pl.edu.pwr.warcaby.protocol.BoardSerializer;

class GuiBoardStateTest {

    @Test
    void shouldSelectMovablePieceHighlightTargetsAndEmitMoveOnSecondClick() {
        GuiBoardState state = new GuiBoardState();
        state.setMyColor(PieceColor.WHITE);
        state.updateBoard(BoardSerializer.serialize(new StandardBoardFactory().createInitialBoard()));
        state.updateTurn(PieceColor.WHITE);

        Position c3 = new Position(2, 2);
        Position b4 = new Position(3, 1);
        Position d4 = new Position(3, 3);
        state.updateLegalMoves(Map.of(c3, List.of(b4, d4)));

        assertTrue(state.isMyTurn());
        assertFalse(state.isBoardFlipped());
        assertEquals(Set.of(c3), state.getMovablePieces());
        assertTrue(state.getHighlightedDestinations().isEmpty());

        // Pierwsze kliknięcie: zaznaczenie C3 -> podświetlenie B4 i D4
        assertTrue(state.handleSquareClick(c3).isEmpty());
        assertEquals(c3, state.getSelectedPosition().orElseThrow());
        assertEquals(Set.of(b4, d4), state.getHighlightedDestinations());

        // Drugie kliknięcie na D4 -> zwraca gotowy obiekt Move(C3-D4)
        Optional<Move> moveOpt = state.handleSquareClick(d4);
        assertTrue(moveOpt.isPresent());
        assertEquals(new Move(c3, d4), moveOpt.get());
        assertTrue(state.getSelectedPosition().isEmpty());
    }

    @Test
    void shouldFlipBoardForBlackAutoSelectDuringMultiCaptureAndLockAfterGameOver() {
        GuiBoardState state = new GuiBoardState();
        state.setMyColor(PieceColor.BLACK);
        assertTrue(state.isBoardFlipped());

        Board custom = new Board();
        custom.setPiece(new Position(4, 4), Piece.king(PieceColor.BLACK));
        custom.setPiece(new Position(2, 2), Piece.man(PieceColor.WHITE));
        state.updateBoard(BoardSerializer.serialize(custom));
        assertEquals(1, state.countPieces(PieceColor.BLACK));
        assertEquals(1, state.countPieces(PieceColor.WHITE));

        // Bicie wielokrotne automatycznie zaznacza zablokowaną figurę
        state.updateTurn(PieceColor.BLACK);
        state.recordConfirmedMove("G7-E5", true);
        Position e5 = new Position(4, 4);
        Position c3 = new Position(2, 2);
        state.updateLegalMoves(Map.of(e5, List.of(c3)));
        assertEquals(e5, state.getSelectedPosition().orElseThrow());
        assertEquals(Set.of(c3), state.getHighlightedDestinations());

        // Po zakończeniu gry kliknięcia są ignorowane
        state.markGameOver(GameOutcome.win(PieceColor.BLACK, GameEndReason.NO_PIECES_LEFT));
        assertTrue(state.isGameOver());
        assertFalse(state.isMyTurn());
        assertTrue(state.handleSquareClick(c3).isEmpty());
    }
}
