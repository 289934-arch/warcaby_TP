package pl.edu.pwr.warcaby.protocol;

/**
 * Typy komunikatów w tekstowym protokole klient-serwer (TCP, UTF-8).
 */
public enum MessageType {
    // Klient -> Serwer
    JOIN,
    MOVE,
    RESIGN,
    QUIT,

    // Serwer -> Klient
    WELCOME,
    INFO,
    BOARD,
    LEGAL_MOVES,
    TURN,
    MOVE_OK,
    GAME_OVER,
    ERROR,
    OPPONENT_LEFT
}
