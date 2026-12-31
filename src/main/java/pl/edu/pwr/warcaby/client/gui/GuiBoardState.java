package pl.edu.pwr.warcaby.client.gui;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;
import pl.edu.pwr.warcaby.protocol.BoardSerializer;
import pl.edu.pwr.warcaby.protocol.MoveNotationParser;

/**
 * Model prezentacji planszy dla klienta GUI (wzorzec MVC/MVP).
 * Niezależny od wątków JavaFX, dzięki czemu logika zaznaczania figur, podświetlania
 * możliwych ruchów oraz wykonywania ruchów myszką jest w pełni testowalna jednostkowo.
 */
public class GuiBoardState {
    private static final String EMPTY_BOARD = ".".repeat(BoardSerializer.EXPECTED_LENGTH);

    private String serializedBoard;
    private char[][] grid;
    private PieceColor myColor;
    private PieceColor currentTurn;
    private Map<Position, List<Position>> legalMoves;
    private Position selectedPosition;
    private Move lastMove;
    private boolean multiCaptureContinuation;
    private GameOutcome gameOutcome;

    public GuiBoardState() {
        initializeState();
    }

    public void reset() {
        initializeState();
    }

    private void initializeState() {
        this.serializedBoard = EMPTY_BOARD;
        this.grid = BoardSerializer.toGrid(EMPTY_BOARD);
        this.myColor = null;
        this.currentTurn = null;
        this.legalMoves = Collections.emptyMap();
        this.selectedPosition = null;
        this.lastMove = null;
        this.multiCaptureContinuation = false;
        this.gameOutcome = null;
    }

    public void setMyColor(PieceColor assignedColor) {
        this.myColor = assignedColor;
    }

    public void updateBoard(String serialized) {
        this.serializedBoard = serialized;
        this.grid = BoardSerializer.toGrid(serialized);
    }

    public void updateTurn(PieceColor turn) {
        this.currentTurn = turn;
        if (!isMyTurn()) {
            this.selectedPosition = null;
        }
    }

    public void updateLegalMoves(Map<Position, List<Position>> moves) {
        this.legalMoves = moves == null ? Collections.emptyMap() : moves;
        if (multiCaptureContinuation && this.legalMoves.size() == 1) {
            this.selectedPosition = this.legalMoves.keySet().iterator().next();
        } else if (selectedPosition != null && !this.legalMoves.containsKey(selectedPosition)) {
            this.selectedPosition = null;
        }
    }

    public void recordConfirmedMove(String moveNotation, boolean continuation) {
        this.multiCaptureContinuation = continuation;
        try {
            this.lastMove = MoveNotationParser.parseMove(moveNotation);
        } catch (IllegalArgumentException ignored) {
            // Zachowujemy poprzednie podświetlenie w razie nietypowego formatu
        }
    }

    public void markGameOver(GameOutcome outcome) {
        this.gameOutcome = outcome;
        this.legalMoves = Collections.emptyMap();
        this.selectedPosition = null;
        this.multiCaptureContinuation = false;
    }

    /**
     * Obsługuje kliknięcie myszką w pole {@code clicked}.
     * Zwraca gotowy ruch do wysłania na serwer, jeśli kliknięto legalne pole docelowe dla zaznaczonej figury.
     */
    public Optional<Move> handleSquareClick(Position clicked) {
        if (clicked == null || !isMyTurn()) {
            return Optional.empty();
        }

        if (selectedPosition != null && legalMoves.getOrDefault(selectedPosition, List.of()).contains(clicked)) {
            Move move = new Move(selectedPosition, clicked);
            selectedPosition = null;
            return Optional.of(move);
        }

        if (legalMoves.containsKey(clicked)) {
            selectedPosition = clicked;
        } else if (!multiCaptureContinuation) {
            selectedPosition = null;
        }
        return Optional.empty();
    }

    public char getCell(Position position) {
        return grid[position.getRow()][position.getCol()];
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public boolean isMyTurn() {
        return myColor != null && myColor == currentTurn && gameOutcome == null;
    }

    public boolean isGameOver() {
        return gameOutcome != null;
    }

    public boolean isBoardFlipped() {
        return myColor == PieceColor.BLACK;
    }

    public Optional<Position> getSelectedPosition() {
        return Optional.ofNullable(selectedPosition);
    }

    public Set<Position> getMovablePieces() {
        return isMyTurn() ? Collections.unmodifiableSet(legalMoves.keySet()) : Collections.emptySet();
    }

    public Set<Position> getHighlightedDestinations() {
        if (!isMyTurn() || selectedPosition == null) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableSet(new HashSet<>(legalMoves.getOrDefault(selectedPosition, List.of())));
    }

    public boolean isLastMoveSquare(Position position) {
        return lastMove != null && (position.equals(lastMove.getFrom()) || position.equals(lastMove.getTo()));
    }

    public boolean isMultiCaptureContinuation() {
        return multiCaptureContinuation;
    }

    public int countPieces(PieceColor color) {
        char manChar = color == PieceColor.WHITE ? 'w' : 'b';
        char kingChar = color == PieceColor.WHITE ? 'W' : 'B';
        return (int) serializedBoard.chars().filter(ch -> ch == manChar || ch == kingChar).count();
    }
}
