package pl.edu.pwr.warcaby.engine.validation;

import pl.edu.pwr.warcaby.engine.rules.CapturePathFinder;
import pl.edu.pwr.warcaby.engine.rules.LegalMoveGenerator;
import pl.edu.pwr.warcaby.engine.strategy.MovementStrategyRegistry;

/**
 * Fabryka budująca domyślny łańcuch walidacji ruchów (Chain of Responsibility) dla zasad 1–8.
 */
public final class ValidationChainFactory {

    private ValidationChainFactory() {
    }

    public static MoveValidationHandler createDefaultChain(MovementStrategyRegistry strategyRegistry,
                                                           CapturePathFinder capturePathFinder,
                                                           LegalMoveGenerator legalMoveGenerator) {
        MoveValidationHandler turnHandler = new TurnValidationHandler();
        turnHandler
                .setNext(new BoundsAndColorValidationHandler())
                .setNext(new PieceOwnershipValidationHandler())
                .setNext(new DestinationEmptyValidationHandler())
                .setNext(new MovementRuleValidationHandler(strategyRegistry))
                .setNext(new MandatoryCaptureValidationHandler(
                        strategyRegistry, capturePathFinder, legalMoveGenerator));
        return turnHandler;
    }
}
