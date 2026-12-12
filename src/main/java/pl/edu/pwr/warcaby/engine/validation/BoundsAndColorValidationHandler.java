package pl.edu.pwr.warcaby.engine.validation;

import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Weryfikuje, czy oba pola mieszczą się na planszy 8x8 i są ciemnymi polami.
 */
public class BoundsAndColorValidationHandler extends MoveValidationHandler {

    @Override
    protected MoveResult check(MoveValidationContext context) {
        Position from = context.getMove().getFrom();
        Position to = context.getMove().getTo();
        if (!from.isValid() || !to.isValid()) {
            return MoveResult.failure(ErrorCode.OUT_OF_BOUNDS,
                    "Współrzędne ruchu wykraczają poza planszę 8x8.");
        }
        if (!from.isDarkSquare() || !to.isDarkSquare()) {
            return MoveResult.failure(ErrorCode.INVALID_FIELD_COLOR,
                    "Ruchy mogą odbywać się wyłącznie po ciemnych polach planszy.");
        }
        return MoveResult.success();
    }
}
