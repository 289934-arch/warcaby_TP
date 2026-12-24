package pl.edu.pwr.warcaby.engine.strategy;

import java.util.Objects;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Reprezentuje pojedynczy skok bicia (ruch figury + pozycję zbitego piona przeciwnika).
 */
public final class CaptureStep {
    private final Move move;
    private final Position capturedPosition;

    public CaptureStep(Move move, Position capturedPosition) {
        this.move = Objects.requireNonNull(move, "Ruch bicia nie może być null");
        this.capturedPosition = Objects.requireNonNull(capturedPosition, "Pozycja zbitego piona nie może być null");
    }

    public Move getMove() {
        return move;
    }

    public Position getCapturedPosition() {
        return capturedPosition;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CaptureStep other)) {
            return false;
        }
        return move.equals(other.move) && capturedPosition.equals(other.capturedPosition);
    }

    @Override
    public int hashCode() {
        return Objects.hash(move, capturedPosition);
    }

    @Override
    public String toString() {
        return move.toNotation() + " (x" + capturedPosition.toNotation() + ")";
    }
}
