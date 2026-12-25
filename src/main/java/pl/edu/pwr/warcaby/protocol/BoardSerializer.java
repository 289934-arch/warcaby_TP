package pl.edu.pwr.warcaby.protocol;

import java.util.Optional;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Serializuje stan planszy 8x8 do 64-znakowego ciągu niezależnego od UI (konsola / JavaFX / Bot).
 * Konwencja: '.' puste pole, 'w' biały pion, 'W' biała damka, 'b' czarny pion, 'B' czarna damka.
 */
public final class BoardSerializer {
    public static final int EXPECTED_LENGTH = Board.SIZE * Board.SIZE;

    private BoardSerializer() {
    }

    public static String serialize(Board board) {
        if (board == null) {
            throw new IllegalArgumentException("Plansza nie może być null");
        }
        StringBuilder sb = new StringBuilder(EXPECTED_LENGTH);
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Optional<Piece> piece = board.getPiece(new Position(row, col));
                sb.append(encodePiece(piece));
            }
        }
        return sb.toString();
    }

    public static char[][] toGrid(String serialized) {
        if (serialized == null || serialized.length() != EXPECTED_LENGTH) {
            throw new IllegalArgumentException(
                    "Nieprawidłowy zapis planszy (oczekiwano " + EXPECTED_LENGTH + " znaków)");
        }
        char[][] grid = new char[Board.SIZE][Board.SIZE];
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                grid[row][col] = serialized.charAt(row * Board.SIZE + col);
            }
        }
        return grid;
    }

    private static char encodePiece(Optional<Piece> pieceOpt) {
        if (pieceOpt.isEmpty()) {
            return '.';
        }
        Piece piece = pieceOpt.get();
        if (piece.getColor() == PieceColor.WHITE) {
            return piece.isKing() ? 'W' : 'w';
        }
        return piece.isKing() ? 'B' : 'b';
    }
}
