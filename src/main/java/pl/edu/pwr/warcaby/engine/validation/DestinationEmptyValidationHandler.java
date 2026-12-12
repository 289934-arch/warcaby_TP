package pl.edu.pwr.warcaby.engine.validation;

import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Weryfikuje, czy pole docelowe jest wolne.
 */
public class DestinationEmptyValidationHandler extends MoveValidationHandler {

    @Override
    protected MoveResult check(MoveValidationContext context) {
        Position to = context.getMove().getTo();
        if (!context.isDestinationEmpty()) {
            return MoveResult.failure(ErrorCode.DESTINATION_OCCUPIED,
                    "Pole docelowe " + to.toNotation() + " jest już zajęte.");
        }
        return MoveResult.success();
    }
}
