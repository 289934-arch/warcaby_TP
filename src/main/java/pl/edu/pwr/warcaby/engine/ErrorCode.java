package pl.edu.pwr.warcaby.engine;

/**
 * Kody błędów zwracane przez walidator ruchów po stronie serwera.
 */
public enum ErrorCode {
    GAME_NOT_STARTED,
    NOT_YOUR_TURN,
    OUT_OF_BOUNDS,
    INVALID_FIELD_COLOR,
    NO_PIECE_AT_SOURCE,
    NOT_YOUR_PIECE,
    DESTINATION_OCCUPIED,
    INVALID_MOVE,
    INVALID_SYNTAX
}
