package pl.edu.pwr.warcaby.engine.validation;

import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.MoveResult;

/**
 * Weryfikuje, czy ruch próbuje wykonać gracz, do którego należy bieżąca tura.
 */
public class TurnValidationHandler extends MoveValidationHandler {

    @Override
    protected MoveResult check(MoveValidationContext context) {
        if (!context.isPlayersTurn()) {
            return MoveResult.failure(ErrorCode.NOT_YOUR_TURN,
                    "To nie Twoja tura. Teraz ruch wykonują: " + context.getCurrentTurn().getDisplayName() + ".");
        }
        return MoveResult.success();
    }
}
