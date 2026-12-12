package pl.edu.pwr.warcaby.engine;

import java.util.Objects;
import java.util.Optional;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Wynik walidacji lub wykonania ruchu w silniku gry.
 */
public final class MoveResult {
    private final boolean valid;
    private final Position capturedPosition;
    private final ErrorCode errorCode;
    private final String errorMessage;

    private MoveResult(boolean valid, Position capturedPosition, ErrorCode errorCode, String errorMessage) {
        this.valid = valid;
        this.capturedPosition = capturedPosition;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public static MoveResult success() {
        return new MoveResult(true, null, null, null);
    }

    public static MoveResult capture(Position capturedPosition) {
        Objects.requireNonNull(capturedPosition, "Pozycja zbitego piona nie może być null");
        return new MoveResult(true, capturedPosition, null, null);
    }

    public static MoveResult failure(ErrorCode errorCode, String errorMessage) {
        Objects.requireNonNull(errorCode, "Kod błędu nie może być null");
        Objects.requireNonNull(errorMessage, "Komunikat błędu nie może być null");
        return new MoveResult(false, null, errorCode, errorMessage);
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

    public Optional<ErrorCode> getErrorCode() {
        return Optional.ofNullable(errorCode);
    }

    public Optional<String> getErrorMessage() {
        return Optional.ofNullable(errorMessage);
    }
}
