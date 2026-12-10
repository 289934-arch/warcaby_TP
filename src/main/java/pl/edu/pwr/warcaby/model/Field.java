package pl.edu.pwr.warcaby.model;

import java.util.Objects;
import java.util.Optional;

/**
 * Pojedyncze pole na planszy 8x8. Przechowuje współrzędne, kolor pola (ciemne/jasne) oraz opcjonalną figurę.
 */
public class Field {
    private final Position position;
    private final boolean dark;
    private Piece piece;

    public Field(Position position) {
        this.position = Objects.requireNonNull(position, "Pozycja pola nie może być null");
        this.dark = position.isDarkSquare();
    }

    public Position getPosition() {
        return position;
    }

    public boolean isDark() {
        return dark;
    }

    public boolean isEmpty() {
        return piece == null;
    }

    public Optional<Piece> getPiece() {
        return Optional.ofNullable(piece);
    }

    public void setPiece(Piece piece) {
        if (piece != null && !dark) {
            throw new IllegalArgumentException("Figura może stać wyłącznie na ciemnym polu: " + position);
        }
        this.piece = piece;
    }

    public Optional<Piece> removePiece() {
        Piece removed = this.piece;
        this.piece = null;
        return Optional.ofNullable(removed);
    }
}
