package pl.edu.pwr.warcaby.client;

import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Position;
import pl.edu.pwr.warcaby.protocol.BoardSerializer;

/**
 * Formatuje zserializowany stan planszy (64 znaki) do czytelnej reprezentacji tekstowej w konsoli.
 * Oznaczenia: 'w'/'W' = biały pion/damka, 'b'/'B' = czarny pion/damka, '.' = wolne ciemne pole, ' ' = jasne pole.
 */
public class ConsoleBoardRenderer {

    public String render(String serializedBoard) {
        char[][] grid = BoardSerializer.toGrid(serializedBoard);
        StringBuilder sb = new StringBuilder();
        sb.append("    A B C D E F G H\n");
        sb.append("  +-----------------+\n");
        for (int row = Board.SIZE - 1; row >= 0; row--) {
            int rowNumber = row + 1;
            sb.append(rowNumber).append(" | ");
            for (int col = 0; col < Board.SIZE; col++) {
                char cell = grid[row][col];
                Position pos = new Position(row, col);
                if (cell == '.') {
                    sb.append(pos.isDarkSquare() ? '.' : ' ');
                } else {
                    sb.append(cell);
                }
                sb.append(' ');
            }
            sb.append("| ").append(rowNumber).append('\n');
        }
        sb.append("  +-----------------+\n");
        sb.append("    A B C D E F G H\n");
        sb.append("Legenda: w/W = biały pion/damka, b/B = czarny pion/damka, . = puste ciemne pole");
        return sb.toString();
    }
}
