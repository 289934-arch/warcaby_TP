package pl.edu.pwr.warcaby.model;

import java.util.Objects;

/**
 * Reprezentuje pojedynczy ruch z pola startowego na pole docelowe (np. A3-B4).
 */
public final class Move {
    private final Position from;
    private final Position to;

    public Move(Position from, Position to) {
        this.from = Objects.requireNonNull(from, "Pole startowe nie może być null");
        this.to = Objects.requireNonNull(to, "Pole docelowe nie może być null");
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public String toNotation() {
        return from.toNotation() + "-" + to.toNotation();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move other)) {
            return false;
        }
        return from.equals(other.from) && to.equals(other.to);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to);
    }

    @Override
    public String toString() {
        return toNotation();
    }
}
