package pl.edu.pwr.warcaby.engine.strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Strategia ruchu damki (zasada 8):
 * - zwykły ruch: po przekątnej o dowolną liczbę wolnych pól do przodu lub do tyłu,
 * - bicie dalekosiężne: przeskoczenie nad dokładnie jednym niezbitym pionem przeciwnika
 *   i lądowanie na dowolnym wolnym polu za nim (o ile nic nie blokuje drogi).
 */
public class KingMovementStrategy implements PieceMovementStrategy {
    private static final int[][] DIAGONAL_DIRECTIONS = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

    @Override
    public MoveResult validateMove(Board board, Piece piece, Move move) {
        int dRow = move.getTo().getRow() - move.getFrom().getRow();
        int dCol = move.getTo().getCol() - move.getFrom().getCol();
        int absRow = Math.abs(dRow);
        int absCol = Math.abs(dCol);

        if (absRow == 0 || absRow != absCol) {
            return MoveResult.failure(ErrorCode.INVALID_MOVE,
                    "Damka może poruszać się wyłącznie po przekątnej.");
        }

        int stepRow = Integer.signum(dRow);
        int stepCol = Integer.signum(dCol);
        Position enemyFound = null;

        int r = move.getFrom().getRow() + stepRow;
        int c = move.getFrom().getCol() + stepCol;
        while (r != move.getTo().getRow() && c != move.getTo().getCol()) {
            Position current = new Position(r, c);
            Optional<Piece> occupant = board.getPiece(current);
            if (occupant.isPresent()) {
                if (occupant.get().getColor() == piece.getColor()) {
                    return MoveResult.failure(ErrorCode.INVALID_MOVE,
                            "Damka nie może przeskakiwać nad własną figurą na polu " + current.toNotation() + ".");
                }
                if (enemyFound != null) {
                    return MoveResult.failure(ErrorCode.INVALID_MOVE,
                            "Damka nie może przeskoczyć nad dwoma pionami w jednym skoku.");
                }
                enemyFound = current;
            }
            r += stepRow;
            c += stepCol;
        }

        if (enemyFound != null) {
            return MoveResult.capture(enemyFound);
        }
        return MoveResult.success();
    }

    @Override
    public List<Move> generateSimpleMoves(Board board, Position from, Piece piece) {
        List<Move> moves = new ArrayList<>();
        for (int[] dir : DIAGONAL_DIRECTIONS) {
            int r = from.getRow() + dir[0];
            int c = from.getCol() + dir[1];
            while (r >= 0 && r < Board.SIZE && c >= 0 && c < Board.SIZE) {
                Position target = new Position(r, c);
                if (!board.getField(target).isEmpty()) {
                    break;
                }
                moves.add(new Move(from, target));
                r += dir[0];
                c += dir[1];
            }
        }
        return moves;
    }

    @Override
    public List<CaptureStep> generateCaptureSteps(Board board, Position from, Piece piece,
                                                  Set<Position> alreadyCaptured) {
        List<CaptureStep> captures = new ArrayList<>();
        for (int[] dir : DIAGONAL_DIRECTIONS) {
            collectDirectionCaptures(board, from, piece, alreadyCaptured, dir[0], dir[1], captures);
        }
        return captures;
    }

    private void collectDirectionCaptures(Board board, Position from, Piece piece,
                                          Set<Position> alreadyCaptured, int stepRow, int stepCol,
                                          List<CaptureStep> captures) {
        int r = from.getRow() + stepRow;
        int c = from.getCol() + stepCol;

        // Szukaj pierwszego napotkanego piona na przekątnej
        Position enemyPos = null;
        while (r >= 0 && r < Board.SIZE && c >= 0 && c < Board.SIZE) {
            Position current = new Position(r, c);
            Optional<Piece> occupant = board.getPiece(current);
            if (occupant.isPresent()) {
                if (occupant.get().getColor() != piece.getColor() && !alreadyCaptured.contains(current)) {
                    enemyPos = current;
                }
                break;
            }
            r += stepRow;
            c += stepCol;
        }

        if (enemyPos == null) {
            return;
        }

        // Wszystkie kolejne puste pola za zbitym pionem są legalnymi polami lądowania
        r = enemyPos.getRow() + stepRow;
        c = enemyPos.getCol() + stepCol;
        while (r >= 0 && r < Board.SIZE && c >= 0 && c < Board.SIZE) {
            Position landing = new Position(r, c);
            if (!board.getField(landing).isEmpty()) {
                break;
            }
            captures.add(new CaptureStep(new Move(from, landing), enemyPos));
            r += stepRow;
            c += stepCol;
        }
    }
}
