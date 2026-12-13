package pl.edu.pwr.warcaby.server;

import java.util.Objects;
import pl.edu.pwr.warcaby.engine.ErrorCode;
import pl.edu.pwr.warcaby.engine.GameEngine;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.protocol.ProtocolMessage;

/**
 * Synchronizowana sesja pojedynczej partii pomiędzy dwoma graczami (Białe i Czarne).
 */
public class GameSession {
    private final GameEngine engine;
    private ClientHandler whitePlayer;
    private ClientHandler blackPlayer;
    private boolean aborted;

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

    public synchronized void handleMove(PieceColor player, Move move) {
        if (aborted) {
            return;
        }
        MoveResult result = engine.makeMove(player, move);
        if (!result.isValid()) {
            ClientHandler sender = getHandler(player);
            if (sender != null) {
                ErrorCode code = result.getErrorCode().orElse(ErrorCode.INVALID_MOVE);
                String msg = result.getErrorMessage().orElse("Nieprawidłowy ruch.");
                sender.sendMessage(ProtocolMessage.error(code.name(), msg));
            }
        }
    }

    public synchronized void handleDisconnect(PieceColor disconnectedColor) {
        if (aborted) {
            return;
        }
        aborted = true;
        ClientHandler other = getHandler(disconnectedColor.opposite());
        if (other != null) {
            other.sendMessage(ProtocolMessage.opponentLeft());
            other.close();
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

    private ClientHandler getHandler(PieceColor color) {
        return color == PieceColor.WHITE ? whitePlayer : blackPlayer;
    }
}
