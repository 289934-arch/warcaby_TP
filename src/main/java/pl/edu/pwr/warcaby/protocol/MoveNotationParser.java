package pl.edu.pwr.warcaby.protocol;

import java.util.Locale;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Parser notacji algebraicznej pól (np. A3) i ruchów (np. A3-B4).
 */
public final class MoveNotationParser {

    private MoveNotationParser() {
    }

    public static Position parsePosition(String token) {
        if (token == null) {
            throw new IllegalArgumentException("Notacja pola nie może być null");
        }
        String normalized = token.trim().toUpperCase(Locale.ROOT);
        if (normalized.length() != 2) {
            throw new IllegalArgumentException("Nieprawidłowe pole: '" + token + "' (oczekiwano np. A3)");
        }
        char colChar = normalized.charAt(0);
        char rowChar = normalized.charAt(1);
        if (colChar < 'A' || colChar > 'H' || rowChar < '1' || rowChar > '8') {
            throw new IllegalArgumentException("Współrzędne poza zakresem A1-H8: '" + token + "'");
        }
        int col = colChar - 'A';
        int row = rowChar - '1';
        return new Position(row, col);
    }

    public static Move parseMove(String notation) {
        if (notation == null || notation.isBlank()) {
            throw new IllegalArgumentException("Pusty zapis ruchu (oczekiwano np. A3-B4)");
        }
        String normalized = notation.trim().toUpperCase(Locale.ROOT);
        String[] parts = normalized.split("[-\\s]+");
        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Nieprawidłowy format ruchu: '" + notation + "' (oczekiwano np. A3-B4)");
        }
        Position from = parsePosition(parts[0]);
        Position to = parsePosition(parts[1]);
        return new Move(from, to);
    }
}
