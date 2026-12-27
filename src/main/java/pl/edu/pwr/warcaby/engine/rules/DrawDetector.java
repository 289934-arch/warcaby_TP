package pl.edu.pwr.warcaby.engine.rules;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import pl.edu.pwr.warcaby.engine.GameEndReason;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.PieceType;

/**
 * Detektor warunków zakończenia partii i remisu zgodnie z zasadą 9:
 * - brak pionów lub brak legalnych ruchów przeciwnika,
 * - 15 kolejnych pełnych ruchów damek obu graczy (30 półruchów) bez bicia i ruchu pionem,
 * - trzykrotne powtórzenie identycznego układu na planszy (z uwzględnieniem strony na ruchu).
 */
public class DrawDetector {
    public static final int MAX_KING_ONLY_HALF_MOVES = 30;
    public static final int MAX_POSITION_REPETITIONS = 3;

    private final Map<String, Integer> positionCounts;
    private int kingOnlyHalfMoves;

    public DrawDetector() {
        this.positionCounts = new HashMap<>();
        this.kingOnlyHalfMoves = 0;
    }

    /**
     * Rejestruje stan początkowy planszy przy starcie partii.
     */
    public void recordInitialPosition(Board board, PieceColor startingTurn) {
        positionCounts.clear();
        kingOnlyHalfMoves = 0;
        incrementPositionCount(board, startingTurn);
    }

    /**
     * Sprawdza warunki końca gry (wygrana albo remis) po zakończeniu pełnej tury gracza.
     */
    public Optional<GameOutcome> evaluateTurnEnd(Board board, LegalMoveGenerator moveGenerator,
                                                 PieceColor mover, PieceColor nextTurn,
                                                 PieceType movedPieceType, boolean wasCapture) {
        if (board.countPieces(nextTurn) == 0) {
            return Optional.of(GameOutcome.win(mover, GameEndReason.NO_PIECES_LEFT));
        }
        if (moveGenerator.getLegalMoves(board, nextTurn).isEmpty()) {
            return Optional.of(GameOutcome.win(mover, GameEndReason.NO_LEGAL_MOVES));
        }
        return recordCompletedTurn(board, movedPieceType, wasCapture, nextTurn).map(GameOutcome::draw);
    }

    /**
     * Aktualizuje liczniki remisowe po zakończeniu pełnej tury gracza.
     */
    public Optional<GameEndReason> recordCompletedTurn(Board board, PieceType movedPieceType,
                                                       boolean wasCapture, PieceColor nextTurn) {
        if (!wasCapture && movedPieceType == PieceType.KING) {
            kingOnlyHalfMoves++;
        } else {
            kingOnlyHalfMoves = 0;
        }

        int repetitions = incrementPositionCount(board, nextTurn);

        if (kingOnlyHalfMoves >= MAX_KING_ONLY_HALF_MOVES) {
            return Optional.of(GameEndReason.FIFTEEN_KING_MOVES_DRAW);
        }
        if (repetitions >= MAX_POSITION_REPETITIONS) {
            return Optional.of(GameEndReason.THREEFOLD_REPETITION);
        }
        return Optional.empty();
    }

    public int getKingOnlyHalfMoves() {
        return kingOnlyHalfMoves;
    }

    public int getPositionCount(Board board, PieceColor turn) {
        return positionCounts.getOrDefault(buildKey(board, turn), 0);
    }

    private int incrementPositionCount(Board board, PieceColor turn) {
        String key = buildKey(board, turn);
        int updated = positionCounts.getOrDefault(key, 0) + 1;
        positionCounts.put(key, updated);
        return updated;
    }

    private String buildKey(Board board, PieceColor turn) {
        return board.toStateKey() + ":" + turn.name();
    }
}
