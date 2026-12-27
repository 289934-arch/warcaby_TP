package pl.edu.pwr.warcaby.engine.rules;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import pl.edu.pwr.warcaby.engine.strategy.CaptureStep;
import pl.edu.pwr.warcaby.engine.strategy.MovementStrategyRegistry;
import pl.edu.pwr.warcaby.engine.strategy.PieceMovementStrategy;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Analizator ścieżek bić wielokrotnych (zasady 5, 6, 7 i 8).
 * Wyznacza maksymalną możliwą liczbę zbitych pionów przy zachowaniu reguły,
 * że zbite piony pozostają na planszy do zakończenia całej sekwencji skoków
 * i nie można przeskoczyć dwa razy nad tym samym pionem.
 */
public class CapturePathFinder {
    private final MovementStrategyRegistry strategyRegistry;

    public CapturePathFinder(MovementStrategyRegistry strategyRegistry) {
        this.strategyRegistry = Objects.requireNonNull(strategyRegistry, "Rejestr strategii nie może być null");
    }

    /**
     * Sprawdza, czy figura stojąca na polu {@code from} ma jakikolwiek dalszy skok bicia.
     */
    public boolean hasFurtherCapture(Board board, Position from, Piece piece, Set<Position> alreadyCaptured) {
        PieceMovementStrategy strategy = strategyRegistry.getStrategy(piece.getType());
        return !strategy.generateCaptureSteps(board, from, piece, alreadyCaptured).isEmpty();
    }

    /**
     * Oblicza maksymalną liczbę pionów możliwych do zbicia przez figurę z pola {@code from},
     * oraz listę pierwszych kroków prowadzących do tego maksimum.
     */
    public CaptureSummary analyzeFrom(Board board, Position from, Piece piece, Set<Position> alreadyCaptured) {
        Board simBoard = board.copy();
        Set<Position> captured = new HashSet<>(alreadyCaptured);
        PieceMovementStrategy strategy = strategyRegistry.getStrategy(piece.getType());
        List<CaptureStep> immediateSteps = strategy.generateCaptureSteps(simBoard, from, piece, captured);

        int maxCaptures = 0;
        List<CaptureStep> bestSteps = new ArrayList<>();

        for (CaptureStep step : immediateSteps) {
            int total = evaluateStepOnSimBoard(simBoard, from, piece, step, captured);
            if (total > maxCaptures) {
                maxCaptures = total;
                bestSteps.clear();
                bestSteps.add(step);
            } else if (total == maxCaptures && total > 0) {
                bestSteps.add(step);
            }
        }
        return new CaptureSummary(maxCaptures, bestSteps);
    }

    /**
     * Oblicza maksymalną łączną liczbę zbić osiągalną po wykonaniu konkretnego skoku {@code move}.
     */
    public int evaluateMoveCaptureCount(Board board, Piece piece, Move move,
                                        Position capturedPos, Set<Position> alreadyCaptured) {
        if (alreadyCaptured.contains(capturedPos)) {
            return 0;
        }
        Board simBoard = board.copy();
        Set<Position> captured = new HashSet<>(alreadyCaptured);
        CaptureStep step = new CaptureStep(move, capturedPos);
        return evaluateStepOnSimBoard(simBoard, move.getFrom(), piece, step, captured);
    }

    private int evaluateStepOnSimBoard(Board simBoard, Position from, Piece piece,
                                       CaptureStep step, Set<Position> captured) {
        Position to = step.getMove().getTo();
        simBoard.movePiece(from, to);
        captured.add(step.getCapturedPosition());

        int remaining = maxRemainingCaptures(simBoard, to, piece, captured);

        captured.remove(step.getCapturedPosition());
        simBoard.movePiece(to, from);
        return 1 + remaining;
    }

    private int maxRemainingCaptures(Board simBoard, Position currentPos, Piece piece, Set<Position> captured) {
        PieceMovementStrategy strategy = strategyRegistry.getStrategy(piece.getType());
        List<CaptureStep> nextSteps = strategy.generateCaptureSteps(simBoard, currentPos, piece, captured);
        int max = 0;
        for (CaptureStep next : nextSteps) {
            int total = evaluateStepOnSimBoard(simBoard, currentPos, piece, next, captured);
            if (total > max) {
                max = total;
            }
        }
        return max;
    }

    /**
     * Niemutowalne podsumowanie maksymalnych bić dostępnych z danego pola.
     */
    public static final class CaptureSummary {
        private final int maxCaptures;
        private final List<CaptureStep> bestSteps;

        public CaptureSummary(int maxCaptures, List<CaptureStep> bestSteps) {
            this.maxCaptures = maxCaptures;
            this.bestSteps = List.copyOf(bestSteps);
        }

        public int getMaxCaptures() {
            return maxCaptures;
        }

        public List<CaptureStep> getBestSteps() {
            return bestSteps;
        }
    }
}
