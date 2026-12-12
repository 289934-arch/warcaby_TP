package pl.edu.pwr.warcaby.engine.strategy;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import pl.edu.pwr.warcaby.model.PieceType;

/**
 * Rejestr strategii ruchu przypisanych do typu figury.
 * W Iteracji 2 wystarczy zarejestrować tutaj KingMovementStrategy dla PieceType.KING.
 */
public class MovementStrategyRegistry {
    private final Map<PieceType, PieceMovementStrategy> strategies;

    public MovementStrategyRegistry() {
        this.strategies = new EnumMap<>(PieceType.class);
        this.strategies.put(PieceType.MAN, new ManMovementStrategy());
    }

    public void register(PieceType type, PieceMovementStrategy strategy) {
        Objects.requireNonNull(type, "Typ figury nie może być null");
        Objects.requireNonNull(strategy, "Strategia nie może być null");
        strategies.put(type, strategy);
    }

    public PieceMovementStrategy getStrategy(PieceType type) {
        PieceMovementStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalStateException("Brak zarejestrowanej strategii ruchu dla typu: " + type);
        }
        return strategy;
    }
}
