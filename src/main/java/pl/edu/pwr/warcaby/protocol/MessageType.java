package pl.edu.pwr.warcaby.protocol;

/**
 * Typy komunikatów w tekstowym protokole klient-serwer (TCP, UTF-8).
 */
public enum MessageType {
    // Klient -> Serwer
    MOVE,
    QUIT,

    // Serwer -> Klient
    WELCOME,
    INFO,
    BOARD,
    TURN,
    MOVE_OK,
    ERROR,
    OPPONENT_LEFT
}
