package pl.edu.pwr.warcaby.engine.strategy;

import java.util.Optional;
import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Strategia ruchu zwykłego piona zgodna z zasadami 3 i 4 (Iteracja 1):
 * - zwykły ruch: po przekątnej o 1 pole do przodu,
 * - bicie pojedyncze: przeskoczenie po przekątnej (do przodu lub do tyłu) nad pionem przeciwnika.
 */
public class ManMovementStrategy implements PieceMovementStrategy {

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
}
