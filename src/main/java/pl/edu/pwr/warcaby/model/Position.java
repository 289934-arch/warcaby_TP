package pl.edu.pwr.warcaby.model;

import java.util.Objects;

/**
 * Niemutowalne współrzędne pola na planszy 8x8 (row: 0..7 odpowiada 1..8, col: 0..7 odpowiada A..H).
 */
public final class Position {
    public static final int BOARD_SIZE = 8;

    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isValid() {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }

    /**
     * Ciemne pola w układzie A1 = ciemne (zgodnie z przykładem A3-B4) spełniają warunek (row + col) % 2 == 0.
     */
    public boolean isDarkSquare() {
        return isValid() && (row + col) % 2 == 0;
    }

    /**
     * Zwraca notację algebraiczną pola, np. A3 lub B4.
     */
    public String toNotation() {
        if (!isValid()) {
            return "(" + row + "," + col + ")";
        }
        char colChar = (char) ('A' + col);
        int rowNum = row + 1;
        return "" + colChar + rowNum;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Position other)) {
            return false;
        }
        return row == other.row && col == other.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return toNotation();
    }
}
