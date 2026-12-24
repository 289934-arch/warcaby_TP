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
 * Strategia ruchu zwykłego piona (zasady 3–5):
 * - zwykły ruch: po przekątnej o 1 pole do przodu,
 * - bicie: przeskoczenie po przekątnej (do przodu lub do tyłu) nad niezbitym jeszcze pionem przeciwnika.
 */
public class ManMovementStrategy implements PieceMovementStrategy {
    private static final int[][] DIAGONAL_DIRECTIONS = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

    @Override
    public MoveResult validateMove(Board board, Piece piece, Move move) {
        int dRow = move.getTo().getRow() - move.getFrom().getRow();
        int dCol = move.getTo().getCol() - move.getFrom().getCol();
        int absRow = Math.abs(dRow);
        int absCol = Math.abs(dCol);

        if (absRow == 1 && absCol == 1) {
            if (dRow == piece.getColor().forwardDirection()) {
                return MoveResult.success();
            }
            return MoveResult.failure(ErrorCode.INVALID_MOVE,
                    "Zwykły pion bez bicia może poruszać się wyłącznie do przodu.");
        }

        if (absRow == 2 && absCol == 2) {
            int midRow = move.getFrom().getRow() + dRow / 2;
            int midCol = move.getFrom().getCol() + dCol / 2;
            Position middlePos = new Position(midRow, midCol);
            Optional<Piece> jumpedPiece = board.getPiece(middlePos);

            if (jumpedPiece.isEmpty()) {
                return MoveResult.failure(ErrorCode.INVALID_MOVE,
                        "Nie można przeskoczyć nad pustym polem " + middlePos.toNotation() + ".");
            }
            if (jumpedPiece.get().getColor() == piece.getColor()) {
                return MoveResult.failure(ErrorCode.INVALID_MOVE,
                        "Nie można bić własnego piona na polu " + middlePos.toNotation() + ".");
            }
            return MoveResult.capture(middlePos);
        }

        return MoveResult.failure(ErrorCode.INVALID_MOVE,
                "Nieprawidłowa odległość lub kierunek ruchu zwykłego piona.");
    }

    @Override
    public List<Move> generateSimpleMoves(Board board, Position from, Piece piece) {
        List<Move> moves = new ArrayList<>();
        int dRow = piece.getColor().forwardDirection();
        int[] dCols = {-1, 1};
        for (int dCol : dCols) {
            Position target = new Position(from.getRow() + dRow, from.getCol() + dCol);
            if (target.isValid() && board.getField(target).isEmpty()) {
                moves.add(new Move(from, target));
            }
        }
        return moves;
    }

    @Override
    public List<CaptureStep> generateCaptureSteps(Board board, Position from, Piece piece,
                                                  Set<Position> alreadyCaptured) {
        List<CaptureStep> captures = new ArrayList<>();
        for (int[] dir : DIAGONAL_DIRECTIONS) {
            Position middle = new Position(from.getRow() + dir[0], from.getCol() + dir[1]);
            Position landing = new Position(from.getRow() + 2 * dir[0], from.getCol() + 2 * dir[1]);
            if (!landing.isValid() || !board.getField(landing).isEmpty()) {
                continue;
            }
            Optional<Piece> middlePiece = board.getPiece(middle);
            if (middlePiece.isPresent()
                    && middlePiece.get().getColor() != piece.getColor()
                    && !alreadyCaptured.contains(middle)) {
                captures.add(new CaptureStep(new Move(from, landing), middle));
            }
        }
        return captures;
    }
}
