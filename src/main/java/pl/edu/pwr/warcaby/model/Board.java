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
}
