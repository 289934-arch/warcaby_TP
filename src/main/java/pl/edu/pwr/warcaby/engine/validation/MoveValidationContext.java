package pl.edu.pwr.warcaby.engine.validation;

import java.util.Objects;
import java.util.Optional;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Kontekst przekazywany wzdłuż łańcucha walidacji ruchu.
 */
public final class MoveValidationContext {
    private final Board board;
    private final PieceColor currentTurn;
    private final PieceColor playerColor;
    private final Move move;

    public MoveValidationContext(Board board, PieceColor currentTurn, PieceColor playerColor, Move move) {
        this.board = Objects.requireNonNull(board, "Plansza nie może być null");
        this.currentTurn = Objects.requireNonNull(currentTurn, "Aktualna tura nie może być null");
        this.playerColor = Objects.requireNonNull(playerColor, "Kolor gracza nie może być null");
        this.move = Objects.requireNonNull(move, "Ruch nie może być null");
    }

    public Board getBoard() {
        return board;
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public PieceColor getPlayerColor() {
        return playerColor;
    }

    public Move getMove() {
        return move;
    }

    public boolean isPlayersTurn() {
        return playerColor == currentTurn;
    }

    public Optional<Piece> getSourcePiece() {
        return board.getPiece(move.getFrom());
    }

    public boolean isDestinationEmpty() {
        return board.getField(move.getTo()).isEmpty();
    }
}
