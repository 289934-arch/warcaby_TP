package pl.edu.pwr.warcaby.engine;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import pl.edu.pwr.warcaby.engine.rules.DrawDetector;
import pl.edu.pwr.warcaby.engine.rules.LegalMoveGenerator;
import pl.edu.pwr.warcaby.engine.state.FinishedState;
import pl.edu.pwr.warcaby.engine.state.GameState;
import pl.edu.pwr.warcaby.engine.state.InProgressState;
import pl.edu.pwr.warcaby.engine.state.MultiCaptureState;
import pl.edu.pwr.warcaby.engine.state.WaitingForPlayersState;
import pl.edu.pwr.warcaby.engine.strategy.MovementStrategyRegistry;
import pl.edu.pwr.warcaby.engine.validation.MoveValidationContext;
import pl.edu.pwr.warcaby.engine.validation.MoveValidationHandler;
import pl.edu.pwr.warcaby.engine.validation.ValidationChainFactory;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.BoardFactory;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.Piece;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;
import pl.edu.pwr.warcaby.model.StandardBoardFactory;

/**
 * Wzorzec Facade — centralny punkt wejścia do logiki gry po stronie serwera.
 * Koordynuje planszę (Board), maszynę stanów (State), łańcuch walidacji (Chain of Responsibility),
 * strategie figur (Strategy), reguły bić wielokrotnych/remisów oraz powiadamianie obserwatorów (Observer).
 */
public class GameEngine {
    private final Board board;
    private final LegalMoveGenerator legalMoveGenerator;
    private final DrawDetector drawDetector;
    private final MoveValidationHandler validationChain;
    private final List<GameEventListener> listeners;
    private GameState state;
    private PieceColor currentTurn;
    private GameOutcome outcome;

    public GameEngine() {
        this(new StandardBoardFactory(), new MovementStrategyRegistry());
    }

    public GameEngine(BoardFactory boardFactory, MovementStrategyRegistry strategyRegistry) {
        Objects.requireNonNull(boardFactory, "Fabryka planszy nie może być null");
        Objects.requireNonNull(strategyRegistry, "Rejestr strategii nie może być null");
        this.board = boardFactory.createInitialBoard();
        this.legalMoveGenerator = new LegalMoveGenerator(strategyRegistry);
        this.drawDetector = new DrawDetector();
        this.validationChain = ValidationChainFactory.createDefaultChain(
                strategyRegistry, legalMoveGenerator.getCapturePathFinder(), legalMoveGenerator);
        this.listeners = new ArrayList<>();
        this.state = new WaitingForPlayersState();
        this.currentTurn = PieceColor.WHITE;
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

    public MoveResult resign(PieceColor player) {
        Objects.requireNonNull(player, "Kolor gracza nie może być null");
        return state.handleResign(this, player);
    }

    public List<Move> getLegalMoves(PieceColor player) {
        Objects.requireNonNull(player, "Kolor gracza nie może być null");
        return state.getLegalMoves(this, player);
    }

    public void initializeDrawTracking() {
        drawDetector.recordInitialPosition(board, currentTurn);
    }

    public MoveResult executeValidatedMove(PieceColor player, Move move) {
        MoveValidationContext context = new MoveValidationContext(board, currentTurn, player, move);
        MoveResult validationResult = validationChain.validate(context);
        if (!validationResult.isValid()) {
            return validationResult;
        }

        Piece movingPiece = board.getPiece(move.getFrom()).orElseThrow();
        board.movePiece(move.getFrom(), move.getTo());

        if (validationResult.isCapture()) {
            Position capturedPos = validationResult.getCapturedPosition().orElseThrow();
            List<Position> pending = new ArrayList<>();
            pending.add(capturedPos);
            return completeCaptureStep(player, move, movingPiece, capturedPos, pending);
        }

        boolean promoted = promoteIfEligible(move.getTo(), movingPiece);
        MoveResult finalResult = MoveResult.success(promoted);
        finalizeTurn(player, move, movingPiece, false, finalResult);
        return finalResult;
    }

    public MoveResult executeMultiCaptureStep(PieceColor player, Move move,
                                              Position activePos, List<Position> existingPending) {
        Set<Position> alreadyCaptured = new HashSet<>(existingPending);
        MoveValidationContext context = new MoveValidationContext(
                board, currentTurn, player, move, activePos, alreadyCaptured);
        MoveResult validationResult = validationChain.validate(context);
        if (!validationResult.isValid()) {
            return validationResult;
        }

        Piece movingPiece = board.getPiece(move.getFrom()).orElseThrow();
        board.movePiece(move.getFrom(), move.getTo());

        Position capturedPos = validationResult.getCapturedPosition().orElseThrow();
        List<Position> updatedPending = new ArrayList<>(existingPending);
        updatedPending.add(capturedPos);
        return completeCaptureStep(player, move, movingPiece, capturedPos, updatedPending);
    }

    public MoveResult executeResignation(PieceColor resigningPlayer) {
        finishGame(GameOutcome.win(resigningPlayer.opposite(), GameEndReason.RESIGNATION));
        return MoveResult.success();
    }

    private MoveResult completeCaptureStep(PieceColor player, Move move, Piece movingPiece,
                                           Position stepCaptured, List<Position> pendingCaptures) {
        Set<Position> capturedSet = new HashSet<>(pendingCaptures);
        boolean hasMoreCaptures = legalMoveGenerator.getCapturePathFinder()
                .hasFurtherCapture(board, move.getTo(), movingPiece, capturedSet);

        if (hasMoreCaptures) {
            transitionTo(new MultiCaptureState(move.getTo(), pendingCaptures));
            MoveResult continuationResult = MoveResult.capture(stepCaptured, pendingCaptures, false, true);
            notifyMoveExecuted(player, move, continuationResult);
            return continuationResult;
        }

        // Zasada 5: zbite piony są zdejmowane z planszy dopiero po zakończeniu całej sekwencji skoków
        for (Position capturedPos : pendingCaptures) {
            board.removePiece(capturedPos);
        }
        // Zasada 7: promocja na damkę następuje wyłącznie, gdy figura kończy cały ruch na linii przemiany
        boolean promoted = promoteIfEligible(move.getTo(), movingPiece);
        transitionTo(new InProgressState());

        MoveResult finalResult = MoveResult.capture(stepCaptured, pendingCaptures, promoted, false);
        finalizeTurn(player, move, movingPiece, true, finalResult);
        return finalResult;
    }

    private boolean promoteIfEligible(Position landingPos, Piece movingPiece) {
        if (!movingPiece.isKing() && board.isPromotionRow(landingPos, movingPiece.getColor())) {
            board.setPiece(landingPos, movingPiece.promote());
            return true;
        }
        return false;
    }

    private void finalizeTurn(PieceColor player, Move move, Piece movedPiece,
                              boolean wasCapture, MoveResult finalResult) {
        PieceColor nextTurn = player.opposite();
        currentTurn = nextTurn;
        Optional<GameOutcome> detectedOutcome = drawDetector.evaluateTurnEnd(
                board, legalMoveGenerator, player, nextTurn, movedPiece.getType(), wasCapture);

        notifyMoveExecuted(player, move, finalResult);

        if (detectedOutcome.isPresent()) {
            finishGame(detectedOutcome.get());
        }
    }

    private void finishGame(GameOutcome gameOutcome) {
        this.outcome = gameOutcome;
        transitionTo(new FinishedState(gameOutcome));
        notifyGameEnded(gameOutcome);
    }

    public void transitionTo(GameState newState) {
        this.state = Objects.requireNonNull(newState, "Nowy stan nie może być null");
    }

    public void notifyGameStarted() {
        for (GameEventListener listener : listeners) {
            listener.onGameStarted(board, currentTurn);
        }
    }

    private void notifyMoveExecuted(PieceColor player, Move move, MoveResult result) {
        for (GameEventListener listener : listeners) {
            listener.onMoveExecuted(player, move, result, board, currentTurn);
        }
    }

    private void notifyGameEnded(GameOutcome gameOutcome) {
        for (GameEventListener listener : listeners) {
            listener.onGameEnded(gameOutcome, board);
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

    public LegalMoveGenerator getLegalMoveGenerator() {
        return legalMoveGenerator;
    }

    public DrawDetector getDrawDetector() {
        return drawDetector;
    }

    public boolean isFinished() {
        return outcome != null;
    }

    public Optional<GameOutcome> getOutcome() {
        return Optional.ofNullable(outcome);
    }
}
