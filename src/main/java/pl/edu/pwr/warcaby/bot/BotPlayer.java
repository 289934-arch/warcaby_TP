package pl.edu.pwr.warcaby.bot;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import pl.edu.pwr.warcaby.engine.GameEngine;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Kontroler bota działającego po stronie serwera.
 * Pobiera legalne ruchy z {@link GameEngine} i wybiera ruch przy użyciu {@link BotMoveStrategy}.
 */
public class BotPlayer {
    public static final long DEFAULT_MOVE_DELAY_MS = 350L;

    private final PieceColor color;
    private final BotMoveStrategy strategy;
    private final long moveDelayMs;

    public BotPlayer(PieceColor color) {
        this(color, new RandomBotMoveStrategy(), DEFAULT_MOVE_DELAY_MS);
    }

    public BotPlayer(PieceColor color, BotMoveStrategy strategy, long moveDelayMs) {
        this.color = Objects.requireNonNull(color, "Kolor bota nie może być null");
        this.strategy = Objects.requireNonNull(strategy, "Strategia bota nie może być null");
        if (moveDelayMs < 0) {
            throw new IllegalArgumentException("Opóźnienie ruchu bota nie może być ujemne");
        }
        this.moveDelayMs = moveDelayMs;
    }

    public PieceColor getColor() {
        return color;
    }

    public long getMoveDelayMs() {
        return moveDelayMs;
    }

    /**
     * Wybiera następny legalny ruch (lub kolejny skok w biciu wielokrotnym) dla bota.
     */
    public Optional<Move> selectNextMove(GameEngine engine) {
        Objects.requireNonNull(engine, "Silnik gry nie może być null");
        if (engine.isFinished() || engine.getCurrentTurn() != color) {
            return Optional.empty();
        }
        List<Move> legalMoves = engine.getLegalMoves(color);
        return strategy.chooseMove(legalMoves, engine.getBoard(), color);
    }

    /**
     * Wykonuje pojedynczy krok ruchu bota bezpośrednio w silniku gry.
     */
    public boolean playSingleStep(GameEngine engine) {
        Optional<Move> chosen = selectNextMove(engine);
        if (chosen.isEmpty()) {
            return false;
        }
        MoveResult result = engine.makeMove(color, chosen.get());
        return result.isValid();
    }

    /**
     * Wykonuje kompletną turę bota (wliczając pełną sekwencję bić wielokrotnych).
     *
     * @return liczba wykonanych skoków/ruchów w tej turze
     */
    public int playFullTurn(GameEngine engine) {
        int steps = 0;
        while (!engine.isFinished() && engine.getCurrentTurn() == color) {
            if (!playSingleStep(engine)) {
                break;
            }
            steps++;
        }
        return steps;
    }
}
