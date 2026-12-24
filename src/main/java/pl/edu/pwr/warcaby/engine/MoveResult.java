package pl.edu.pwr.warcaby.engine;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Wynik walidacji lub wykonania ruchu w silniku gry.
 */
public final class MoveResult {
    private final boolean valid;
    private final Position capturedPosition;
    private final List<Position> capturedPositions;
    private final boolean promoted;
    private final boolean multiCaptureContinuation;
    private final ErrorCode errorCode;
    private final String errorMessage;

    private MoveResult(boolean valid, Position capturedPosition, List<Position> capturedPositions,
                       boolean promoted, boolean multiCaptureContinuation,
                       ErrorCode errorCode, String errorMessage) {
        this.valid = valid;
        this.capturedPosition = capturedPosition;
        this.capturedPositions = List.copyOf(capturedPositions);
        this.promoted = promoted;
        this.multiCaptureContinuation = multiCaptureContinuation;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public static MoveResult success() {
        return new MoveResult(true, null, List.of(), false, false, null, null);
    }

    public static MoveResult success(boolean promoted) {
        return new MoveResult(true, null, List.of(), promoted, false, null, null);
    }

    public static MoveResult capture(Position capturedPosition) {
        Objects.requireNonNull(capturedPosition, "Pozycja zbitego piona nie może być null");
        return new MoveResult(true, capturedPosition, List.of(capturedPosition), false, false, null, null);
    }

    public static MoveResult capture(Position stepCaptured, List<Position> allCaptured,
                                     boolean promoted, boolean multiCaptureContinuation) {
        Objects.requireNonNull(stepCaptured, "Pozycja zbitego piona nie może być null");
        Objects.requireNonNull(allCaptured, "Lista zbitych pionów nie może być null");
        return new MoveResult(true, stepCaptured, allCaptured, promoted, multiCaptureContinuation, null, null);
    }

    public static MoveResult failure(ErrorCode errorCode, String errorMessage) {
        Objects.requireNonNull(errorCode, "Kod błędu nie może być null");
        Objects.requireNonNull(errorMessage, "Komunikat błędu nie może być null");
        return new MoveResult(false, null, List.of(), false, false, errorCode, errorMessage);
    }

    public boolean isValid() {
        return valid;
    }

    public boolean isCapture() {
        return capturedPosition != null;
    }

    public Optional<Position> getCapturedPosition() {
        return Optional.ofNullable(capturedPosition);
    }

    public List<Position> getCapturedPositions() {
        return capturedPositions;
    }

    public boolean isPromoted() {
        return promoted;
    }

    public boolean isMultiCaptureContinuation() {
        return multiCaptureContinuation;
    }

    public Optional<ErrorCode> getErrorCode() {
        return Optional.ofNullable(errorCode);
    }

    public Optional<String> getErrorMessage() {
        return Optional.ofNullable(errorMessage);
    }
}
