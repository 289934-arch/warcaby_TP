package pl.edu.pwr.warcaby.engine.validation;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Kontekst przekazywany wzdłuż łańcucha walidacji ruchu.
 */
public final class MoveValidationContext {
    private final Board board;
    private final PieceColor currentTurn;
    private final PieceColor playerColor;
    private final Move move;
    private final Position lockedPiecePosition;
    private final Set<Position> alreadyCaptured;

    public MoveValidationContext(Board board, PieceColor currentTurn, PieceColor playerColor, Move move) {
        this(board, currentTurn, playerColor, move, null, Set.of());
    }

    public MoveValidationContext(Board board, PieceColor currentTurn, PieceColor playerColor, Move move,
                                 Position lockedPiecePosition, Set<Position> alreadyCaptured) {
        this.board = Objects.requireNonNull(board, "Plansza nie może być null");
        this.currentTurn = Objects.requireNonNull(currentTurn, "Aktualna tura nie może być null");
        this.playerColor = Objects.requireNonNull(playerColor, "Kolor gracza nie może być null");
        this.move = Objects.requireNonNull(move, "Ruch nie może być null");
        this.lockedPiecePosition = lockedPiecePosition;
        this.alreadyCaptured = alreadyCaptured == null ? Set.of() : Set.copyOf(alreadyCaptured);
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

    public Optional<Position> getLockedPiecePosition() {
        return Optional.ofNullable(lockedPiecePosition);
    }

    public Set<Position> getAlreadyCaptured() {
        return alreadyCaptured;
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
