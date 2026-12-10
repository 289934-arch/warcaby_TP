package pl.edu.pwr.warcaby.model;

/**
 * Kolor gracza i jego pionów w warcabach klasycznych.
 */
public enum PieceColor {
    WHITE(1, "Białe"),
    BLACK(-1, "Czarne");

    private final int forwardStep;
    private final String displayName;

    PieceColor(int forwardStep, String displayName) {
        this.forwardStep = forwardStep;
        this.displayName = displayName;
    }

    /**
     * Kierunek ruchu do przodu dla zwykłego piona (+1 dla białych, -1 dla czarnych).
     */
    public int forwardDirection() {
        return forwardStep;
    }

    /**
     * Zwraca kolor przeciwnika.
     */
    public PieceColor opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    public String getDisplayName() {
        return displayName;
    }
}
