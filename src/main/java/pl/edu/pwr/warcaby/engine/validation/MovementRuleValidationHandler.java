package pl.edu.pwr.warcaby.engine.validation;

import java.util.Objects;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.engine.strategy.MovementStrategyRegistry;
import pl.edu.pwr.warcaby.engine.strategy.PieceMovementStrategy;
import pl.edu.pwr.warcaby.model.Piece;

/**
 * Końcowe ogniwo łańcucha — deleguje sprawdzenie geometrii ruchu i bicia do strategii figury.
 */
public class MovementRuleValidationHandler extends MoveValidationHandler {
    private final MovementStrategyRegistry strategyRegistry;

    public MovementRuleValidationHandler(MovementStrategyRegistry strategyRegistry) {
        this.strategyRegistry = Objects.requireNonNull(strategyRegistry, "Rejestr strategii nie może być null");
    }

    @Override
    protected MoveResult check(MoveValidationContext context) {
        Piece piece = context.getBoard().getPiece(context.getMove().getFrom()).orElseThrow();
        PieceMovementStrategy strategy = strategyRegistry.getStrategy(piece.getType());
        return strategy.validateMove(context.getBoard(), piece, context.getMove());
    }
}
