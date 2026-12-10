package pl.edu.pwr.warcaby.model;

/**
 * Standardowa fabryka planszy 8x8 z 12 białymi pionami w wierszach 1-3 oraz 12 czarnymi w wierszach 6-8.
 */
public class StandardBoardFactory implements BoardFactory {
    private static final int WHITE_LAST_START_ROW = 2;
    private static final int BLACK_FIRST_START_ROW = 5;

    @Override
    public Board createInitialBoard() {
        Board board = new Board();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Position pos = new Position(row, col);
                if (!pos.isDarkSquare()) {
                    continue;
                }
                if (row <= WHITE_LAST_START_ROW) {
                    board.setPiece(pos, Piece.man(PieceColor.WHITE));
                } else if (row >= BLACK_FIRST_START_ROW) {
                    board.setPiece(pos, Piece.man(PieceColor.BLACK));
                }
            }
        }
        return board;
    }
}
