package pl.edu.pwr.warcaby.server;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import pl.edu.pwr.warcaby.bot.BotPlayer;
import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.GameEngine;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.protocol.ProtocolMessage;

/**
 * Synchronizowana sesja pojedynczej partii (PvP dwóch graczy albo tryb 1-osobowy z serwerowym botem).
 */
public class GameSession {
    private final GameEngine engine;
    private ClientHandler whitePlayer;
    private ClientHandler blackPlayer;
    private BotPlayer botPlayer;
    private ExecutorService botExecutor;
    private boolean aborted;
    private boolean botTurnScheduled;

    public GameSession() {
        this(new GameEngine());
    }

    public GameSession(GameEngine engine) {
        this.engine = Objects.requireNonNull(engine, "Silnik gry nie może być null");
        this.engine.addListener(new NetworkBroadcastListener(this));
    }

    public synchronized void attachFirstPlayer(ClientHandler handler) {
        this.whitePlayer = Objects.requireNonNull(handler, "Handler gracza Białych nie może być null");
        whitePlayer.sendMessage(ProtocolMessage.welcome(PieceColor.WHITE));
        whitePlayer.sendMessage(ProtocolMessage.info("Połączono jako Białe. Oczekiwanie na drugiego gracza..."));
    }

    public synchronized boolean attachSecondPlayerAndStart(ClientHandler handler) {
        if (aborted) {
            return false;
        }
        this.blackPlayer = Objects.requireNonNull(handler, "Handler gracza Czarnych nie może być null");
        blackPlayer.sendMessage(ProtocolMessage.welcome(PieceColor.BLACK));
        engine.startGame();
        return true;
    }

    public synchronized void attachHumanVsBotAndStart(ClientHandler humanHandler, PieceColor humanColor,
                                                      BotPlayer bot, ExecutorService executor) {
        Objects.requireNonNull(humanHandler, "Handler gracza nie może być null");
        Objects.requireNonNull(humanColor, "Kolor gracza nie może być null");
        Objects.requireNonNull(bot, "Bot nie może być null");
        Objects.requireNonNull(executor, "Executor bota nie może być null");

        if (humanColor == PieceColor.WHITE) {
            this.whitePlayer = humanHandler;
        } else {
            this.blackPlayer = humanHandler;
        }
        this.botPlayer = bot;
        this.botExecutor = executor;

        humanHandler.sendMessage(ProtocolMessage.welcome(humanColor));
        humanHandler.sendMessage(ProtocolMessage.info(
                "Tryb jednoosobowy: grasz jako " + humanColor.getDisplayName()
                        + " przeciwko botowi (" + bot.getColor().getDisplayName() + ")."));
        engine.startGame();
        scheduleBotTurnIfNeeded();
    }

    public synchronized void handleMove(PieceColor player, Move move) {
        if (aborted) {
            return;
        }
        MoveResult result = engine.makeMove(player, move);
        if (!result.isValid()) {
            sendError(player, result);
            return;
        }
        scheduleBotTurnIfNeeded();
    }

    public synchronized void handleResign(PieceColor player) {
        if (aborted) {
            return;
        }
        MoveResult result = engine.resign(player);
        if (!result.isValid()) {
            sendError(player, result);
        }
    }

    public synchronized void handleDisconnect(PieceColor disconnectedColor) {
        if (aborted) {
            return;
        }
        aborted = true;
        if (!engine.isFinished()) {
            ClientHandler other = getHandler(disconnectedColor.opposite());
            if (other != null) {
                other.sendMessage(ProtocolMessage.opponentLeft());
                other.close();
            }
        }
    }

    public synchronized void broadcast(ProtocolMessage message) {
        if (whitePlayer != null) {
            whitePlayer.sendMessage(message);
        }
        if (blackPlayer != null) {
            blackPlayer.sendMessage(message);
        }
    }

    public synchronized void broadcastLegalMoves() {
        if (engine.isFinished()) {
            broadcast(ProtocolMessage.emptyLegalMoves());
            return;
        }
        PieceColor active = engine.getCurrentTurn();
        List<Move> activeMoves = engine.getLegalMoves(active);

        ClientHandler activeHandler = getHandler(active);
        if (activeHandler != null) {
            activeHandler.sendMessage(ProtocolMessage.legalMoves(activeMoves));
        }

        ClientHandler waitingHandler = getHandler(active.opposite());
        if (waitingHandler != null) {
            waitingHandler.sendMessage(ProtocolMessage.emptyLegalMoves());
        }
    }

    public synchronized boolean isAborted() {
        return aborted;
    }

    public synchronized void closeAll() {
        aborted = true;
        if (whitePlayer != null) {
            whitePlayer.close();
        }
        if (blackPlayer != null) {
            blackPlayer.close();
        }
    }

    private void sendError(PieceColor player, MoveResult result) {
        ClientHandler sender = getHandler(player);
        if (sender != null) {
            ErrorCode code = result.getErrorCode().orElse(ErrorCode.INVALID_MOVE);
            String msg = result.getErrorMessage().orElse("Nieprawidłowy ruch.");
            sender.sendMessage(ProtocolMessage.error(code.name(), msg));
        }
    }

    private void scheduleBotTurnIfNeeded() {
        if (botPlayer == null || botExecutor == null || aborted || engine.isFinished() || botTurnScheduled) {
            return;
        }
        if (engine.getCurrentTurn() != botPlayer.getColor()) {
            return;
        }
        botTurnScheduled = true;
        botExecutor.execute(this::runBotTurnLoop);
    }

    private void runBotTurnLoop() {
        try {
            while (true) {
                long delayMs;
                synchronized (this) {
                    if (shouldStopBot()) {
                        return;
                    }
                    delayMs = botPlayer.getMoveDelayMs();
                }

                if (delayMs > 0) {
                    try {
                        Thread.sleep(delayMs);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                synchronized (this) {
                    if (shouldStopBot()) {
                        return;
                    }
                    boolean moved = botPlayer.playSingleStep(engine);
                    if (!moved || shouldStopBot()) {
                        return;
                    }
                }
            }
        } finally {
            synchronized (this) {
                botTurnScheduled = false;
            }
        }
    }

    private boolean shouldStopBot() {
        return aborted || engine.isFinished() || botPlayer == null
                || engine.getCurrentTurn() != botPlayer.getColor();
    }

    private ClientHandler getHandler(PieceColor color) {
        return color == PieceColor.WHITE ? whitePlayer : blackPlayer;
    }
}
