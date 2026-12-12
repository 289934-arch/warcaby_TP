package pl.edu.pwr.warcaby.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import pl.edu.pwr.warcaby.engine.state.GameState;
import pl.edu.pwr.warcaby.engine.state.WaitingForPlayersState;
import pl.edu.pwr.warcaby.engine.strategy.MovementStrategyRegistry;
import pl.edu.pwr.warcaby.engine.validation.BoundsAndColorValidationHandler;
import pl.edu.pwr.warcaby.engine.validation.DestinationEmptyValidationHandler;
import pl.edu.pwr.warcaby.engine.validation.MoveValidationContext;
import pl.edu.pwr.warcaby.engine.validation.MoveValidationHandler;
import pl.edu.pwr.warcaby.engine.validation.MovementRuleValidationHandler;
import pl.edu.pwr.warcaby.engine.validation.PieceOwnershipValidationHandler;
import pl.edu.pwr.warcaby.engine.validation.TurnValidationHandler;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.BoardFactory;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;
import pl.edu.pwr.warcaby.model.StandardBoardFactory;

/**
 * Wzorzec Facade — centralny punkt wejścia do logiki gry po stronie serwera.
 * Koordynuje planszę (Board), stan gry (State), łańcuch walidacji (Chain of Responsibility),
 * strategie figur (Strategy) oraz powiadamianie obserwatorów (Observer).
 */
public class GameEngine {
    private final Board board;
    private final MoveValidationHandler validationChain;
    private final List<GameEventListener> listeners;
    private GameState state;
    private PieceColor currentTurn;

    public GameEngine() {
        this(new StandardBoardFactory(), new MovementStrategyRegistry());
    }

    public GameEngine(BoardFactory boardFactory, MovementStrategyRegistry strategyRegistry) {
        Objects.requireNonNull(boardFactory, "Fabryka planszy nie może być null");
        Objects.requireNonNull(strategyRegistry, "Rejestr strategii nie może być null");
        this.board = boardFactory.createInitialBoard();
        this.validationChain = buildDefaultValidationChain(strategyRegistry);
        this.listeners = new ArrayList<>();
        this.state = new WaitingForPlayersState();
        this.currentTurn = PieceColor.WHITE;
    }

    private MoveValidationHandler buildDefaultValidationChain(MovementStrategyRegistry strategyRegistry) {
        MoveValidationHandler turnHandler = new TurnValidationHandler();
        turnHandler
                .setNext(new BoundsAndColorValidationHandler())
                .setNext(new PieceOwnershipValidationHandler())
                .setNext(new DestinationEmptyValidationHandler())
                .setNext(new MovementRuleValidationHandler(strategyRegistry));
        return turnHandler;
    }

    public void addListener(GameEventListener listener) {
        Objects.requireNonNull(listener, "Obserwator nie może być null");
        listeners.add(listener);
    }

    public void removeListener(GameEventListener listener) {
        listeners.remove(listener);
    }

    public void startGame() {
        state.startGame(this);
    }

    public MoveResult makeMove(PieceColor player, Move move) {
        Objects.requireNonNull(player, "Kolor gracza nie może być null");
        Objects.requireNonNull(move, "Ruch nie może być null");
        return state.handleMove(this, player, move);
    }

    public MoveResult executeValidatedMove(PieceColor player, Move move) {
        MoveValidationContext context = new MoveValidationContext(board, currentTurn, player, move);
        MoveResult result = validationChain.validate(context);
        if (!result.isValid()) {
            return result;
        }

        board.movePiece(move.getFrom(), move.getTo());
        Position capturedPos = result.getCapturedPosition().orElse(null);
        if (capturedPos != null) {
            board.removePiece(capturedPos);
        }

        currentTurn = currentTurn.opposite();
        notifyMoveExecuted(player, move, capturedPos);
        return result;
    }

    public void transitionTo(GameState newState) {
        this.state = Objects.requireNonNull(newState, "Nowy stan nie może być null");
    }

    public void notifyGameStarted() {
        for (GameEventListener listener : listeners) {
            listener.onGameStarted(board, currentTurn);
        }
    }

    private void notifyMoveExecuted(PieceColor player, Move move, Position capturedPosition) {
        for (GameEventListener listener : listeners) {
            listener.onMoveExecuted(player, move, capturedPosition, board, currentTurn);
        }
    }

    public Board getBoard() {
        return board;
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public GameState getState() {
        return state;
    }
}
