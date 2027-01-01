package pl.edu.pwr.warcaby.server;

import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import pl.edu.pwr.warcaby.bot.BotPlayer;
import pl.edu.pwr.warcaby.bot.RandomBotMoveStrategy;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Wielowątkowy serwer TCP dla gry Warcaby.
 * Obsługuje zarówno parowanie graczy w sesje 2-osobowe (PvP), jak i tryb 1-osobowy z serwerowym botem.
 */
public class CheckersServer {
    private final int requestedPort;
    private final PrintStream logOut;
    private final long botMoveDelayMs;
    private final ExecutorService executorService;
    private final List<GameSession> sessions;
    private final Object matchmakingLock = new Object();

    private ServerSocket serverSocket;
    private GameSession pendingSession;
    private volatile boolean running;

    public CheckersServer(int port, PrintStream logOut) {
        this(port, logOut, BotPlayer.DEFAULT_MOVE_DELAY_MS);
    }

    public CheckersServer(int port, PrintStream logOut, long botMoveDelayMs) {
        this.requestedPort = port;
        this.logOut = Objects.requireNonNull(logOut, "Strumień logów nie może być null");
        this.botMoveDelayMs = botMoveDelayMs;
        this.executorService = Executors.newCachedThreadPool();
        this.sessions = new CopyOnWriteArrayList<>();
    }

    /**
     * Otwiera gniazdo nasłuchujące (przydatne m.in. w testach z portem 0).
     */
    public void bind() throws IOException {
        if (serverSocket == null) {
            serverSocket = new ServerSocket(requestedPort);
            running = true;
            logOut.println("[SERWER] Nasłuchiwanie na porcie " + serverSocket.getLocalPort() + "...");
        }
    }

    public int getLocalPort() {
        if (serverSocket == null) {
            return requestedPort;
        }
        return serverSocket.getLocalPort();
    }

    public void start() throws IOException {
        bind();
        while (running) {
            try {
                handleNewConnection(serverSocket.accept());
            } catch (IOException ex) {
                if (running) {
                    logOut.println("[SERWER] Błąd podczas akceptowania połączenia: " + ex.getMessage());
                }
            }
        }
    }

    void joinPvp(ClientHandler handler) {
        synchronized (matchmakingLock) {
            if (pendingSession == null || pendingSession.isAborted()) {
                GameSession newSession = new GameSession();
                sessions.add(newSession);
                handler.attachToSession(newSession, PieceColor.WHITE);
                newSession.attachFirstPlayer(handler);
                pendingSession = newSession;
                logOut.println("[SERWER] Gracz 1 (WHITE) dołączył do kolejki PvP: " + handler.getRemoteAddress());
            } else {
                GameSession readySession = pendingSession;
                handler.attachToSession(readySession, PieceColor.BLACK);
                if (readySession.attachSecondPlayerAndStart(handler)) {
                    pendingSession = null;
                    logOut.println("[SERWER] Gracz 2 (BLACK) dołączył — rozpoczęto partię PvP.");
                } else {
                    GameSession freshSession = new GameSession();
                    sessions.add(freshSession);
                    handler.attachToSession(freshSession, PieceColor.WHITE);
                    freshSession.attachFirstPlayer(handler);
                    pendingSession = freshSession;
                }
            }
        }
    }

    void joinBot(ClientHandler handler, PieceColor preferredHumanColor) {
        GameSession botSession = new GameSession();
        sessions.add(botSession);
        PieceColor botColor = preferredHumanColor.opposite();
        BotPlayer bot = new BotPlayer(botColor, new RandomBotMoveStrategy(), botMoveDelayMs);

        handler.attachToSession(botSession, preferredHumanColor);
        botSession.attachHumanVsBotAndStart(handler, preferredHumanColor, bot, executorService);
        logOut.println("[SERWER] Rozpoczęto partię z botem (gracz=" + preferredHumanColor
                + ", bot=" + botColor + ") dla " + handler.getRemoteAddress());
    }

    private void handleNewConnection(Socket clientSocket) {
        try {
            ClientHandler handler = new ClientHandler(clientSocket, this);
            executorService.execute(handler);
        } catch (IOException ex) {
            logOut.println("[SERWER] Nie udało się zainicjalizować klienta: " + ex.getMessage());
            closeQuietly(clientSocket);
        }
    }

    public void stop() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
                // Zamykanie serwera
            }
        }
        for (GameSession session : sessions) {
            session.closeAll();
        }
        executorService.shutdownNow();
    }

    private void closeQuietly(Socket socket) {
        try {
            socket.close();
        } catch (IOException ignored) {
            // Ignorujemy błąd przy awaryjnym zamykaniu gniazda
        }
    }
}
