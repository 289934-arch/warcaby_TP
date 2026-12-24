package pl.edu.pwr.warcaby.model;

import java.util.Objects;
import java.util.Optional;

/**
 * Model obiektowy planszy do warcabów o wymiarach 8x8 (64 pola: 32 jasne i 32 ciemne).
 */
public class Board {
    public static final int SIZE = Position.BOARD_SIZE;

    private final Field[][] fields;

    public Board() {
        this.fields = new Field[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                this.fields[row][col] = new Field(new Position(row, col));
            }
        }
    }

    public boolean isWithinBounds(Position position) {
        return position != null && position.isValid();
    }

    public Field getField(Position position) {
        Objects.requireNonNull(position, "Pozycja nie może być null");
        if (!position.isValid()) {
            throw new IllegalArgumentException("Pozycja poza planszą: " + position);
        }
        return fields[position.getRow()][position.getCol()];
    }

    public Optional<Piece> getPiece(Position position) {
        return getField(position).getPiece();
    }

    public void setPiece(Position position, Piece piece) {
        getField(position).setPiece(piece);
    }

    public Optional<Piece> removePiece(Position position) {
        return getField(position).removePiece();
    }

    public void movePiece(Position from, Position to) {
        Field source = getField(from);
        Field target = getField(to);
        Piece movingPiece = source.getPiece()
                .orElseThrow(() -> new IllegalStateException("Brak figury na polu startowym: " + from));
        if (!target.isEmpty()) {
            throw new IllegalStateException("Pole docelowe jest zajęte: " + to);
        }
        source.removePiece();
        target.setPiece(movingPiece);
    }

    public int countPieces(PieceColor color) {
        Objects.requireNonNull(color, "Kolor nie może być null");
        int count = 0;
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Optional<Piece> piece = fields[row][col].getPiece();
                if (piece.isPresent() && piece.get().getColor() == color) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Sprawdza, czy dana pozycja leży na linii przemiany dla podanego koloru (rząd 8 dla białych, rząd 1 dla czarnych).
     */
    public boolean isPromotionRow(Position position, PieceColor color) {
        Objects.requireNonNull(position, "Pozycja nie może być null");
        Objects.requireNonNull(color, "Kolor nie może być null");
        return color == PieceColor.WHITE ? position.getRow() == SIZE - 1 : position.getRow() == 0;
    }

    /**
     * Tworzy głęboką kopię planszy (używane przy symulacji ścieżek bić wielokrotnych).
     */
    public Board copy() {
        Board copy = new Board();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Optional<Piece> piece = fields[row][col].getPiece();
                if (piece.isPresent()) {
                    copy.setPiece(new Position(row, col), piece.get());
                }
            }
        }
        return copy;
    }

    /**
     * Zwraca kanoniczny klucz układu figur na planszy (64 znaki: ., w, W, b, B) na potrzeby detekcji powtórzeń.
     */
    public String toStateKey() {
        StringBuilder sb = new StringBuilder(SIZE * SIZE);
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Optional<Piece> pieceOpt = fields[row][col].getPiece();
                if (pieceOpt.isEmpty()) {
                    sb.append('.');
                } else {
                    Piece piece = pieceOpt.get();
                    if (piece.getColor() == PieceColor.WHITE) {
                        sb.append(piece.isKing() ? 'W' : 'w');
                    } else {
                        sb.append(piece.isKing() ? 'B' : 'b');
                    }
                }
            }
        }
        return sb.toString();
    }
}
