package pl.edu.pwr.warcaby.model;

import java.util.Objects;

/**
 * Reprezentuje figurę warcabową o określonym kolorze i typie.
 */
public final class Piece {
    private final PieceColor color;
    private final PieceType type;

    public Piece(PieceColor color, PieceType type) {
        this.color = Objects.requireNonNull(color, "Kolor figury nie może być null");
        this.type = Objects.requireNonNull(type, "Typ figury nie może być null");
    }

    public static Piece man(PieceColor color) {
        return new Piece(color, PieceType.MAN);
    }

    public PieceColor getColor() {
        return color;
    }

    public PieceType getType() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Piece other)) {
            return false;
        }
        return color == other.color && type == other.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, type);
    }

    @Override
    public String toString() {
        return color + "_" + type;
    }
}
