package pl.edu.pwr.warcaby.client;

import java.io.PrintStream;
import java.util.Objects;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Konsolowa implementacja widoku {@link GameView} (kompatybilna z Iteracją 1 i 2).
 */
public class ConsoleGameView implements GameView {
    private static final String BANNER_LINE = "=========================================";

    private final PrintStream out;
    private final ConsoleBoardRenderer renderer;
    private PieceColor myColor;

    public ConsoleGameView(PrintStream out) {
        this(out, new ConsoleBoardRenderer());
    }

    public ConsoleGameView(PrintStream out, ConsoleBoardRenderer renderer) {
        this.out = Objects.requireNonNull(out, "Strumień wyjściowy nie może być null");
        this.renderer = Objects.requireNonNull(renderer, "Renderer planszy nie może być null");
    }

    @Override
    public synchronized void onWelcome(PieceColor assignedColor) {
        this.myColor = assignedColor;
        out.println(BANNER_LINE);
        out.println("Witaj w Warcabach! Twój kolor: " + assignedColor.getDisplayName()
                + " (" + (assignedColor == PieceColor.WHITE ? "w/W" : "b/B") + ")");
        out.println(BANNER_LINE);
    }

    @Override
    public synchronized void onInfo(String message) {
        out.println("[INFO] " + message);
    }

    @Override
    public synchronized void onBoardUpdated(String serializedBoard) {
        out.println();
        out.println(renderer.render(serializedBoard));
        out.println();
    }

    @Override
    public synchronized void onTurnChanged(PieceColor currentTurn) {
        if (currentTurn == myColor) {
            out.println(">>> TWOJA TURA (" + currentTurn.getDisplayName()
                    + "). Wpisz ruch (np. A3-B4), 'resign' lub 'quit':");
        } else {
            out.println("... Tura przeciwnika (" + currentTurn.getDisplayName() + "). Oczekiwanie na ruch...");
        }
    }

    @Override
    public synchronized void onMoveConfirmed(PieceColor player, String moveNotation, String capturedNotation) {
        onMoveConfirmed(player, moveNotation, capturedNotation, false, false);
    }

    @Override
    public synchronized void onMoveConfirmed(PieceColor player, String moveNotation, String capturedNotation,
                                             boolean promoted, boolean continuation) {
        StringBuilder sb = new StringBuilder();
        sb.append("[RUCH] ").append(player.getDisplayName()).append(": ").append(moveNotation);
        if (capturedNotation != null) {
            sb.append(" (zbito pion na polu ").append(capturedNotation).append(')');
        }
        if (promoted) {
            sb.append(" [DAMKA!]");
        }
        if (continuation) {
            sb.append(" [KONTYNUACJA BICIA]");
        }
        out.println(sb);
    }

    @Override
    public synchronized void onGameOver(GameOutcome outcome) {
        out.println(BANNER_LINE);
        out.println("KONIEC GRY: " + outcome.formatSummary());
        out.println(BANNER_LINE);
    }

    @Override
    public synchronized void onError(String code, String message) {
        out.println("[BŁĄD - " + code + "] " + message);
    }

    @Override
    public synchronized void onOpponentLeft() {
        out.println("[INFO] Przeciwnik opuścił grę. Zakończenie sesji.");
    }

    @Override
    public synchronized void onDisconnected(String reason) {
        out.println("[ROZŁĄCZONO] " + reason);
    }
}
