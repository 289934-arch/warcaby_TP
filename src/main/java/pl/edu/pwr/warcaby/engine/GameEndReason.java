package pl.edu.pwr.warcaby.engine;

/**
 * Powód zakończenia partii zgodnie z zasadą 9.
 */
public enum GameEndReason {
    NO_PIECES_LEFT("Przeciwnik stracił wszystkie piony."),
    NO_LEGAL_MOVES("Przeciwnik nie ma żadnego legalnego ruchu (wszystkie piony zablokowane)."),
    RESIGNATION("Gracz poddał partię."),
    FIFTEEN_KING_MOVES_DRAW("Remis: 15 kolejnych ruchów damek obu graczy bez bicia i ruchu pionem."),
    THREEFOLD_REPETITION("Remis: identyczny układ na planszy powtórzył się trzykrotnie.");

    private final String description;

    GameEndReason(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
