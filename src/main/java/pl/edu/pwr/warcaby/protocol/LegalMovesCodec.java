package pl.edu.pwr.warcaby.protocol;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Koder/dekoder listy legalnych ruchów wysyłanych przez serwer do klienta (np. A3:B4;C3:B4,D4)
 * na potrzeby podświetlania dozwolonych ruchów w GUI bez duplikowania logiki gry po stronie klienta.
 */
public final class LegalMovesCodec {

    private LegalMovesCodec() {
    }

    public static String encode(List<Move> moves) {
        if (moves == null || moves.isEmpty()) {
            return "";
        }
        Map<String, SortedSet<String>> grouped = new TreeMap<>();
        for (Move move : moves) {
            grouped.computeIfAbsent(move.getFrom().toNotation(), k -> new TreeSet<>())
                    .add(move.getTo().toNotation());
        }

        StringBuilder sb = new StringBuilder();
        boolean firstGroup = true;
        for (Map.Entry<String, SortedSet<String>> entry : grouped.entrySet()) {
            if (!firstGroup) {
                sb.append(';');
            }
            firstGroup = false;
            sb.append(entry.getKey()).append(':');
            sb.append(String.join(",", entry.getValue()));
        }
        return sb.toString();
    }

    public static Map<Position, List<Position>> decode(String payload) {
        if (payload == null || payload.isBlank()) {
            return Collections.emptyMap();
        }
        Map<Position, List<Position>> result = new LinkedHashMap<>();
        String[] entries = payload.trim().split(";");
        for (String entry : entries) {
            if (entry.isBlank()) {
                continue;
            }
            String[] parts = entry.split(":");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Nieprawidłowy wpis LEGAL_MOVES: " + entry);
            }
            Position from = MoveNotationParser.parsePosition(parts[0]);
            String[] targets = parts[1].split(",");
            List<Position> destinations = new ArrayList<>(targets.length);
            for (String targetToken : targets) {
                if (!targetToken.isBlank()) {
                    destinations.add(MoveNotationParser.parsePosition(targetToken));
                }
            }
            result.put(from, List.copyOf(destinations));
        }
        return Collections.unmodifiableMap(result);
    }
}
