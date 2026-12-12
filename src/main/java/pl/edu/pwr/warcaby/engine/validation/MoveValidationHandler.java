package pl.edu.pwr.warcaby.engine.validation;

import pl.edu.pwr.warcaby.engine.MoveResult;

/**
 * Wzorzec Chain of Responsibility — bazowy ogniwo łańcucha walidacji ruchów po stronie serwera.
 */
public abstract class MoveValidationHandler {
    private MoveValidationHandler next;

    public MoveValidationHandler setNext(MoveValidationHandler nextHandler) {
        this.next = nextHandler;
        return nextHandler;
    }

    public MoveResult validate(MoveValidationContext context) {
        MoveResult result = check(context);
        if (!result.isValid()) {
            return result;
        }
        if (next != null) {
            return next.validate(context);
        }
        return result;
    }

    protected abstract MoveResult check(MoveValidationContext context);
}
