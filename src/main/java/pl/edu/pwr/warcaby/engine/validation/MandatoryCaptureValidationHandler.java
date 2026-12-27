package pl.edu.pwr.warcaby.engine.validation;

import java.util.Objects;
import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.engine.rules.CapturePathFinder;
import pl.edu.pwr.warcaby.engine.rules.LegalMoveGenerator;
import pl.edu.pwr.warcaby.engine.strategy.MovementStrategyRegistry;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Ogniwo łańcucha walidacji (Chain of Responsibility) egzekwujące zasady 5 i 6:
 * - obowiązek kontynuowania bicia tym samym pionem w trakcie bicia wielokrotnego,
 * - zakaz dwukrotnego przeskakiwania nad tym samym pionem,
 * - przymus bicia oraz obowiązek wyboru ścieżki o maksymalnej liczbie zbitych pionów.
 */
public class MandatoryCaptureValidationHandler extends MoveValidationHandler {
    private final MovementStrategyRegistry strategyRegistry;
    private final CapturePathFinder capturePathFinder;
    private final LegalMoveGenerator legalMoveGenerator;

    public MandatoryCaptureValidationHandler(MovementStrategyRegistry strategyRegistry,
                                             CapturePathFinder capturePathFinder,
                                             LegalMoveGenerator legalMoveGenerator) {
        this.strategyRegistry = Objects.requireNonNull(strategyRegistry, "Rejestr strategii nie może być null");
        this.capturePathFinder = Objects.requireNonNull(capturePathFinder, "Analizator bić nie może być null");
        this.legalMoveGenerator = Objects.requireNonNull(legalMoveGenerator, "Generator ruchów nie może być null");
    }

    @Override
    protected MoveResult check(MoveValidationContext context) {
        Position lockedPos = context.getLockedPiecePosition().orElse(null);
        if (lockedPos != null && !lockedPos.equals(context.getMove().getFrom())) {
            return MoveResult.failure(ErrorCode.MULTI_CAPTURE_IN_PROGRESS,
                    "Musisz kontynuować bicie wielokrotne figurą na polu " + lockedPos.toNotation() + ".");
        }

        Piece piece = context.getSourcePiece().orElseThrow();
        MoveResult geometryResult = strategyRegistry
                .getStrategy(piece.getType())
                .validateMove(context.getBoard(), piece, context.getMove());

        if (!geometryResult.isValid()) {
            return geometryResult;
        }

        int requiredMaxCaptures = legalMoveGenerator.getMaxCaptureCount(
                context.getBoard(), context.getPlayerColor(), lockedPos, context.getAlreadyCaptured());

        if (requiredMaxCaptures == 0) {
            return geometryResult;
        }

        if (!geometryResult.isCapture()) {
            return MoveResult.failure(ErrorCode.MANDATORY_CAPTURE,
                    "Bicie jest obowiązkowe (dostępna ścieżka bicia o długości " + requiredMaxCaptures + ").");
        }

        Position capturedPos = geometryResult.getCapturedPosition().orElseThrow();
        if (context.getAlreadyCaptured().contains(capturedPos)) {
            return MoveResult.failure(ErrorCode.INVALID_MOVE,
                    "Nie można przeskoczyć dwa razy nad tym samym pionem na polu "
                            + capturedPos.toNotation() + ".");
        }

        int chosenCaptures = capturePathFinder.evaluateMoveCaptureCount(
                context.getBoard(), piece, context.getMove(), capturedPos, context.getAlreadyCaptured());

        if (chosenCaptures < requiredMaxCaptures) {
            return MoveResult.failure(ErrorCode.MAX_CAPTURE_REQUIRED,
                    "Musisz wybrać ścieżkę bijącą maksymalną liczbę pionów ("
                            + requiredMaxCaptures + ", wybrano " + chosenCaptures + ").");
        }

        return geometryResult;
    }
}
