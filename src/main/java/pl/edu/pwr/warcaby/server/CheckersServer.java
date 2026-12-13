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
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Wielowątkowy serwer TCP dla gry Warcaby. Paruje napływających klientów w 2-osobowe sesje {@link GameSession}.
 */
public class CheckersServer {
    private final int requestedPort;
    private final PrintStream logOut;
    private final ExecutorService executorService;
    private final List<GameSession> sessions;
    private final Object matchmakingLock = new Object();

    private ServerSocket serverSocket;
    private GameSession pendingSession;
    private volatile boolean running;

    public CheckersServer(int port, PrintStream logOut) {
        this.requestedPort = port;
        this.logOut = Objects.requireNonNull(logOut, "Strumień logów nie może być null");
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

    private void handleNewConnection(Socket clientSocket) {
        try {
            ClientHandler handler;
            synchronized (matchmakingLock) {
                if (pendingSession == null || pendingSession.isAborted()) {
                    GameSession newSession = new GameSession();
                    sessions.add(newSession);
                    handler = new ClientHandler(clientSocket, PieceColor.WHITE, newSession);
                    newSession.attachFirstPlayer(handler);
                    pendingSession = newSession;
                    logOut.println("[SERWER] Gracz 1 (WHITE) połączony z " + clientSocket.getRemoteSocketAddress());
                } else {
                    GameSession readySession = pendingSession;
                    handler = new ClientHandler(clientSocket, PieceColor.BLACK, readySession);
                    if (readySession.attachSecondPlayerAndStart(handler)) {
                        pendingSession = null;
                        logOut.println("[SERWER] Gracz 2 (BLACK) połączony — rozpoczęto partię.");
                    } else {
                        // Gracz 1 rozłączył się w ostatniej chwili — tworzymy nową sesję dla bieżącego gracza
                        GameSession freshSession = new GameSession();
                        sessions.add(freshSession);
                        handler = new ClientHandler(clientSocket, PieceColor.WHITE, freshSession);
                        freshSession.attachFirstPlayer(handler);
                        pendingSession = freshSession;
                    }
                }
            }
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
