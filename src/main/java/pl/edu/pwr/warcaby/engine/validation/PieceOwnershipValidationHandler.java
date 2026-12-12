package pl.edu.pwr.warcaby.engine.validation;

import java.util.Optional;
import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Weryfikuje, czy na polu startowym stoi figura należąca do gracza wykonującego ruch.
 */
public class PieceOwnershipValidationHandler extends MoveValidationHandler {

    @Override
    protected MoveResult check(MoveValidationContext context) {
        Position from = context.getMove().getFrom();
        Optional<Piece> piece = context.getSourcePiece();
        if (piece.isEmpty()) {
            return MoveResult.failure(ErrorCode.NO_PIECE_AT_SOURCE,
                    "Na polu " + from.toNotation() + " nie ma żadnego piona.");
        }
        if (piece.get().getColor() != context.getPlayerColor()) {
            return MoveResult.failure(ErrorCode.NOT_YOUR_PIECE,
                    "Pion na polu " + from.toNotation() + " należy do przeciwnika.");
        }
        return MoveResult.success();
    }
}
