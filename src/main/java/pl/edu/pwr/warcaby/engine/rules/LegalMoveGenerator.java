package pl.edu.pwr.warcaby.engine.rules;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import pl.edu.pwr.warcaby.engine.strategy.CaptureStep;
import pl.edu.pwr.warcaby.engine.strategy.MovementStrategyRegistry;
import pl.edu.pwr.warcaby.engine.strategy.PieceMovementStrategy;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Generator wszystkich legalnych ruchów gracza z uwzględnieniem zasad 3–8
 * (ruchy zwykłe, przymus bicia, maksymalna liczba zbitych pionów, bicie wielokrotne i damki).
 * Wykorzystywany przez walidator, podświetlanie ruchów w GUI oraz serwerowego bota.
 */
public class LegalMoveGenerator {
    private final MovementStrategyRegistry strategyRegistry;
    private final CapturePathFinder capturePathFinder;

    public LegalMoveGenerator(MovementStrategyRegistry strategyRegistry, CapturePathFinder capturePathFinder) {
        this.strategyRegistry = Objects.requireNonNull(strategyRegistry, "Rejestr strategii nie może być null");
        this.capturePathFinder = Objects.requireNonNull(capturePathFinder, "Analizator bić nie może być null");
    }

    public LegalMoveGenerator(MovementStrategyRegistry strategyRegistry) {
        this(strategyRegistry, new CapturePathFinder(strategyRegistry));
    }

    public CapturePathFinder getCapturePathFinder() {
        return capturePathFinder;
    }

    /**
     * Zwraca maksymalną możliwą liczbę zbić dla podanego gracza (lub dla zablokowanego piona w biciu wielokrotnym).
     */
    public int getMaxCaptureCount(Board board, PieceColor player,
                                  Position lockedPiecePosition, Set<Position> alreadyCaptured) {
        if (lockedPiecePosition != null) {
            return getMaxCapturesForPosition(board, player, lockedPiecePosition, alreadyCaptured);
        }

        int globalMax = 0;
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                int maxForPiece = getMaxCapturesForPosition(board, player, new Position(row, col), alreadyCaptured);
                if (maxForPiece > globalMax) {
                    globalMax = maxForPiece;
                }
            }
        }
        return globalMax;
    }

    /**
     * Zwraca pełną listę legalnych ruchów dla gracza na początku tury.
     */
    public List<Move> getLegalMoves(Board board, PieceColor player) {
        return getLegalMoves(board, player, null, Set.of());
    }

    /**
     * Zwraca pełną listę legalnych ruchów (z opcjonalnym zablokowaniem na jednym pionie w trakcie bicia wielokrotnego).
     */
    public List<Move> getLegalMoves(Board board, PieceColor player,
                                    Position lockedPiecePosition, Set<Position> alreadyCaptured) {
        if (lockedPiecePosition != null) {
            return getLockedPieceCaptures(board, player, lockedPiecePosition, alreadyCaptured);
        }

        List<Move> bestCaptures = collectBestCaptures(board, player, alreadyCaptured);
        if (!bestCaptures.isEmpty()) {
            return bestCaptures;
        }
        return collectSimpleMoves(board, player);
    }

    private int getMaxCapturesForPosition(Board board, PieceColor player,
                                          Position pos, Set<Position> alreadyCaptured) {
        Optional<Piece> pieceOpt = board.getPiece(pos);
        if (pieceOpt.isEmpty() || pieceOpt.get().getColor() != player) {
            return 0;
        }
        return capturePathFinder.analyzeFrom(board, pos, pieceOpt.get(), alreadyCaptured).getMaxCaptures();
    }

    private List<Move> getLockedPieceCaptures(Board board, PieceColor player,
                                              Position lockedPos, Set<Position> alreadyCaptured) {
        Optional<Piece> lockedPiece = board.getPiece(lockedPos);
        if (lockedPiece.isEmpty() || lockedPiece.get().getColor() != player) {
            return List.of();
        }
        CapturePathFinder.CaptureSummary summary = capturePathFinder.analyzeFrom(
                board, lockedPos, lockedPiece.get(), alreadyCaptured);
        return extractMoves(summary.getBestSteps());
    }

    private List<Move> collectBestCaptures(Board board, PieceColor player, Set<Position> alreadyCaptured) {
        int globalMaxCaptures = 0;
        List<CaptureStep> bestSteps = new ArrayList<>();

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Position pos = new Position(row, col);
                Optional<Piece> pieceOpt = board.getPiece(pos);
                if (pieceOpt.isEmpty() || pieceOpt.get().getColor() != player) {
                    continue;
                }
                CapturePathFinder.CaptureSummary summary = capturePathFinder.analyzeFrom(
                        board, pos, pieceOpt.get(), alreadyCaptured);
                if (summary.getMaxCaptures() > globalMaxCaptures) {
                    globalMaxCaptures = summary.getMaxCaptures();
                    bestSteps.clear();
                    bestSteps.addAll(summary.getBestSteps());
                } else if (summary.getMaxCaptures() == globalMaxCaptures && globalMaxCaptures > 0) {
                    bestSteps.addAll(summary.getBestSteps());
                }
            }
        }
        return extractMoves(bestSteps);
    }

    private List<Move> collectSimpleMoves(Board board, PieceColor player) {
        List<Move> simpleMoves = new ArrayList<>();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Position pos = new Position(row, col);
                Optional<Piece> pieceOpt = board.getPiece(pos);
                if (pieceOpt.isPresent() && pieceOpt.get().getColor() == player) {
                    Piece piece = pieceOpt.get();
                    PieceMovementStrategy strategy = strategyRegistry.getStrategy(piece.getType());
                    simpleMoves.addAll(strategy.generateSimpleMoves(board, pos, piece));
                }
            }
        }
        return simpleMoves;
    }

    private List<Move> extractMoves(List<CaptureStep> steps) {
        List<Move> moves = new ArrayList<>(steps.size());
        for (CaptureStep step : steps) {
            moves.add(step.getMove());
        }
        return moves;
    }
}
