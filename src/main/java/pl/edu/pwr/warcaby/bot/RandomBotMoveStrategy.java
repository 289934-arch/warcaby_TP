package pl.edu.pwr.warcaby.bot;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Domyślna strategia bota — wybiera losowy, ale zawsze legalny ruch z puli ruchów wyznaczonych przez silnik gry.
 */
public class RandomBotMoveStrategy implements BotMoveStrategy {
    private final Random random;

    public RandomBotMoveStrategy() {
        this(new Random());
    }

    public RandomBotMoveStrategy(Random random) {
        this.random = Objects.requireNonNull(random, "Generator losowy nie może być null");
    }

    @Override
    public Optional<Move> chooseMove(List<Move> legalMoves, Board board, PieceColor botColor) {
        if (legalMoves == null || legalMoves.isEmpty()) {
            return Optional.empty();
        }
        int index = random.nextInt(legalMoves.size());
        return Optional.of(legalMoves.get(index));
    }
}
