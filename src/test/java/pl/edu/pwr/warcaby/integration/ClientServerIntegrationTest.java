package pl.edu.pwr.warcaby.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.edu.pwr.warcaby.client.GameView;
import pl.edu.pwr.warcaby.client.NetworkClient;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;
import pl.edu.pwr.warcaby.protocol.GameMode;
import pl.edu.pwr.warcaby.server.CheckersServer;

class ClientServerIntegrationTest {
    private CheckersServer server;
    private Thread serverThread;
    private int port;
    private volatile boolean stopping;

    @BeforeEach
    void startServer() throws Exception {
        stopping = false;
        PrintStream silentOut = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        server = new CheckersServer(0, silentOut, 0L);
        server.bind();
        port = server.getLocalPort();
        serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (IOException ex) {
                if (!stopping) {
                    throw new IllegalStateException(ex);
                }
            }
        }, "test-checkers-server");
        serverThread.setDaemon(true);
        serverThread.start();
    }

    @AfterEach
    void stopServer() throws Exception {
        stopping = true;
        server.stop();
        serverThread.join(2000);
    }

    @Test
    void shouldConnectTwoPvpPlayersValidateMovesSendLegalMovesAndHandleResignation() throws Exception {
        RecordingView whiteView = new RecordingView();
        RecordingView blackView = new RecordingView();
        NetworkClient whiteClient = new NetworkClient(whiteView);
        NetworkClient blackClient = new NetworkClient(blackView);

        try {
            whiteClient.connect("127.0.0.1", port);
            whiteClient.sendJoin(GameMode.PVP);
            assertEquals("WELCOME:WHITE", whiteView.awaitEvent("WELCOME:"));

            // Ruch przed dołączeniem 2. gracza powinien zostać odrzucony przez stan WaitingForPlayersState
            whiteClient.sendMove("A3-B4");
            assertEquals("ERROR:GAME_NOT_STARTED", whiteView.awaitEvent("ERROR:"));

            blackClient.connect("127.0.0.1", port);
            blackClient.sendJoin(GameMode.PVP);
            assertEquals("WELCOME:BLACK", blackView.awaitEvent("WELCOME:"));
            assertEquals(64, whiteView.awaitBoard().length());
            assertEquals(64, blackView.awaitBoard().length());
            assertEquals("TURN:WHITE", whiteView.awaitEvent("TURN:"));
            assertEquals("TURN:WHITE", blackView.awaitEvent("TURN:"));

            // Serwer przesłał Białym legalne ruchy do podświetlenia w GUI
            assertTrue(whiteView.awaitEvent("LEGAL_MOVES:").startsWith("LEGAL_MOVES:"));
            assertFalse(whiteView.getLatestLegalMoves().isEmpty());

            // 1. Białe: C3-B4
            whiteClient.sendMove("C3-B4");
            assertEquals("MOVE_OK:WHITE:C3-B4:NONE", whiteView.awaitEvent("MOVE_OK:"));
            assertEquals("MOVE_OK:WHITE:C3-B4:NONE", blackView.awaitEvent("MOVE_OK:"));
            assertEquals(64, whiteView.awaitBoard().length());
            assertEquals(64, blackView.awaitBoard().length());
            assertEquals("TURN:BLACK", whiteView.awaitEvent("TURN:"));
            assertEquals("TURN:BLACK", blackView.awaitEvent("TURN:"));

            // Białe próbują ruszyć się poza turą -> ERROR NOT_YOUR_TURN
            whiteClient.sendMove("A3-B4");
            assertEquals("ERROR:NOT_YOUR_TURN", whiteView.awaitEvent("ERROR:"));

            // 2. Czarne: D6-C5 (wystawia pion C5 pod obowiązkowe bicie B4-D6)
            blackClient.sendMove("D6-C5");
            assertEquals("MOVE_OK:BLACK:D6-C5:NONE", whiteView.awaitEvent("MOVE_OK:"));
            assertEquals("MOVE_OK:BLACK:D6-C5:NONE", blackView.awaitEvent("MOVE_OK:"));
            assertEquals(64, whiteView.awaitBoard().length());
            assertEquals(64, blackView.awaitBoard().length());
            assertEquals("TURN:WHITE", whiteView.awaitEvent("TURN:"));
            assertEquals("TURN:WHITE", blackView.awaitEvent("TURN:"));

            // 3. Próba zwykłego ruchu E3-D4 zamiast obowiązkowego bicia B4-D6 -> ERROR MANDATORY_CAPTURE
            whiteClient.sendMove("E3-D4");
            assertEquals("ERROR:MANDATORY_CAPTURE", whiteView.awaitEvent("ERROR:"));

            // 4. Białe wykonują obowiązkowe bicie B4-D6 nad C5
            whiteClient.sendMove("B4-D6");
            assertEquals("MOVE_OK:WHITE:B4-D6:C5", whiteView.awaitEvent("MOVE_OK:"));
            assertEquals("MOVE_OK:WHITE:B4-D6:C5", blackView.awaitEvent("MOVE_OK:"));
            String whiteBoardAfterCapture = whiteView.awaitBoard();
            String blackBoardAfterCapture = blackView.awaitBoard();
            assertEquals("TURN:BLACK", whiteView.awaitEvent("TURN:"));
            assertEquals("TURN:BLACK", blackView.awaitEvent("TURN:"));

            assertEquals(whiteBoardAfterCapture, blackBoardAfterCapture);
            assertEquals(12, whiteBoardAfterCapture.chars().filter(c -> c == 'w').count());
            assertEquals(11, whiteBoardAfterCapture.chars().filter(c -> c == 'b').count());

            // 5. Czarne poddają partię -> GAME_OVER WIN RESIGNATION WHITE dla obu graczy
            blackClient.sendResign();
            assertEquals("GAME_OVER:WIN:RESIGNATION:WHITE", whiteView.awaitEvent("GAME_OVER:"));
            assertEquals("GAME_OVER:WIN:RESIGNATION:WHITE", blackView.awaitEvent("GAME_OVER:"));
        } finally {
            whiteClient.close();
            blackClient.close();
        }
    }

    @Test
    void shouldNotifyOpponentLeftWhenPlayerDisconnectsDuringActiveGame() throws Exception {
        RecordingView whiteView = new RecordingView();
        RecordingView blackView = new RecordingView();
        NetworkClient whiteClient = new NetworkClient(whiteView);
        NetworkClient blackClient = new NetworkClient(blackView);

        try {
            whiteClient.connect("127.0.0.1", port);
            whiteClient.sendJoin(GameMode.PVP);
            assertEquals("WELCOME:WHITE", whiteView.awaitEvent("WELCOME:"));

            blackClient.connect("127.0.0.1", port);
            blackClient.sendJoin(GameMode.PVP);
            assertEquals("WELCOME:BLACK", blackView.awaitEvent("WELCOME:"));
            assertEquals("TURN:WHITE", blackView.awaitEvent("TURN:"));

            whiteClient.sendQuit();
            assertEquals("OPPONENT_LEFT", blackView.awaitEvent("OPPONENT_LEFT"));
        } finally {
            whiteClient.close();
            blackClient.close();
        }
    }

    @Test
    void shouldPlaySinglePlayerGameAgainstServerSideBot() throws Exception {
        RecordingView humanView = new RecordingView();
        NetworkClient humanClient = new NetworkClient(humanView);

        try {
            humanClient.connect("127.0.0.1", port);
            humanClient.sendJoinBot(PieceColor.WHITE);

            assertEquals("WELCOME:WHITE", humanView.awaitEvent("WELCOME:"));
            assertEquals(64, humanView.awaitBoard().length());
            assertEquals("TURN:WHITE", humanView.awaitEvent("TURN:"));
            assertTrue(humanView.awaitEvent("LEGAL_MOVES:").startsWith("LEGAL_MOVES:"));

            // Człowiek wykonuje poprawny ruch otwierający A3-B4
            humanClient.sendMove("A3-B4");
            assertEquals("MOVE_OK:WHITE:A3-B4:NONE", humanView.awaitEvent("MOVE_OK:"));
            assertEquals(64, humanView.awaitBoard().length());

            // Serwerowy bot (BLACK) powinien automatycznie odpowiedzieć poprawnym ruchem i oddać turę Białym
            String botMoveEvent = humanView.awaitEvent("MOVE_OK:BLACK:");
            assertNotNull(botMoveEvent);
            assertEquals(64, humanView.awaitBoard().length());
            assertEquals("TURN:WHITE", humanView.awaitEvent("TURN:WHITE"));

            // Człowiek może poddać partię przeciwko botowi
            humanClient.sendResign();
            assertEquals("GAME_OVER:WIN:RESIGNATION:BLACK", humanView.awaitEvent("GAME_OVER:"));
        } finally {
            humanClient.close();
        }
    }

    private static final class RecordingView implements GameView {
        private static final String BOARD_PREFIX = "BOARD:";
        private final BlockingQueue<String> events = new LinkedBlockingQueue<>();
        private volatile Map<Position, List<Position>> latestLegalMoves = Map.of();

        @Override
        public void onWelcome(PieceColor assignedColor) {
            events.add("WELCOME:" + assignedColor.name());
        }

        @Override
        public void onInfo(String message) {
            events.add("INFO:" + message);
        }

        @Override
        public void onBoardUpdated(String serializedBoard) {
            events.add(BOARD_PREFIX + serializedBoard);
        }

        @Override
        public void onLegalMovesUpdated(Map<Position, List<Position>> legalMoves) {
            this.latestLegalMoves = legalMoves;
            events.add("LEGAL_MOVES:" + legalMoves.size());
        }

        @Override
        public void onTurnChanged(PieceColor currentTurn) {
            events.add("TURN:" + currentTurn.name());
        }

        @Override
        public void onMoveConfirmed(PieceColor player, String moveNotation, String capturedNotation) {
            events.add("MOVE_OK:" + player.name() + ":" + moveNotation + ":"
                    + (capturedNotation == null ? "NONE" : capturedNotation));
        }

        @Override
        public void onGameOver(GameOutcome outcome) {
            String summary = outcome.isDraw()
                    ? "DRAW:" + outcome.getReason().name()
                    : "WIN:" + outcome.getReason().name() + ":" + outcome.getWinner().orElseThrow().name();
            events.add("GAME_OVER:" + summary);
        }

        @Override
        public void onError(String code, String message) {
            events.add("ERROR:" + code);
        }

        @Override
        public void onOpponentLeft() {
            events.add("OPPONENT_LEFT");
        }

        @Override
        public void onDisconnected(String reason) {
            events.add("DISCONNECTED:" + reason);
        }

        Map<Position, List<Position>> getLatestLegalMoves() {
            return latestLegalMoves;
        }

        String awaitBoard() throws InterruptedException {
            String event = awaitEvent(BOARD_PREFIX);
            return event.substring(BOARD_PREFIX.length());
        }

        String awaitEvent(String prefix) throws InterruptedException {
            long deadline = System.currentTimeMillis() + 5000;
            List<String> skipped = new ArrayList<>();
            while (System.currentTimeMillis() < deadline) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0) {
                    break;
                }
                String event = events.poll(Math.min(remaining, 200), TimeUnit.MILLISECONDS);
                if (event == null) {
                    continue;
                }
                if (event.startsWith(prefix)) {
                    return event;
                }
                skipped.add(event);
            }
            fail("Nie otrzymano zdarzenia z prefiksem: " + prefix + ". Pominięte zdarzenia: " + skipped);
            return null;
        }
    }
}
