package pl.edu.pwr.warcaby.engine.strategy;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import pl.edu.pwr.warcaby.model.PieceType;

/**
 * Rejestr strategii ruchu przypisanych do typu figury (MAN oraz KING).
 */
public class MovementStrategyRegistry {
    private final Map<PieceType, PieceMovementStrategy> strategies;

    public MovementStrategyRegistry() {
        this.strategies = new EnumMap<>(PieceType.class);
        this.strategies.put(PieceType.MAN, new ManMovementStrategy());
        this.strategies.put(PieceType.KING, new KingMovementStrategy());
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
