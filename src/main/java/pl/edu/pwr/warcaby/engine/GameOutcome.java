package pl.edu.pwr.warcaby.engine;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Niemutowalny wynik zakończonej partii (wygrana jednego z graczy albo remis).
 */
public final class GameOutcome {
    private final PieceColor winner;
    private final GameEndReason reason;

    private GameOutcome(PieceColor winner, GameEndReason reason) {
        this.winner = winner;
        this.reason = Objects.requireNonNull(reason, "Powód zakończenia gry nie może być null");
    }

    public static GameOutcome win(PieceColor winner, GameEndReason reason) {
        Objects.requireNonNull(winner, "Zwycięzca nie może być null");
        return new GameOutcome(winner, reason);
    }

    public static GameOutcome draw(GameEndReason reason) {
        return new GameOutcome(null, reason);
    }

    public boolean isDraw() {
        return winner == null;
    }

    public Optional<PieceColor> getWinner() {
        return Optional.ofNullable(winner);
    }

    public GameEndReason getReason() {
        return reason;
    }

    public String formatSummary() {
        if (isDraw()) {
            return "REMIS — " + reason.getDescription();
        }
        return "WYGRYWAJĄ " + winner.getDisplayName().toUpperCase(Locale.forLanguageTag("pl"))
                + " — " + reason.getDescription();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GameOutcome other)) {
            return false;
        }
        return winner == other.winner && reason == other.reason;
    }

    @Override
    public int hashCode() {
        return Objects.hash(winner, reason);
    }

    @Override
    public String toString() {
        return formatSummary();
    }
}
