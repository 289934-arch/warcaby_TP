package pl.edu.pwr.warcaby.client;

import java.io.PrintStream;
import java.util.Objects;
import pl.edu.pwr.warcaby.model.PieceColor;

/**
 * Konsolowa implementacja widoku {@link GameView} dla Iteracji 1.
 */
public class ConsoleGameView implements GameView {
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
        out.println("=========================================");
        out.println("Witaj w Warcabach! Twój kolor: " + assignedColor.getDisplayName()
                + " (" + (assignedColor == PieceColor.WHITE ? "w" : "b") + ")");
        out.println("=========================================");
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
                    + "). Wpisz ruch (np. A3-B4) lub 'quit':");
        } else {
            out.println("... Tura przeciwnika (" + currentTurn.getDisplayName() + "). Oczekiwanie na ruch...");
        }
    }

    @Override
    public synchronized void onMoveConfirmed(PieceColor player, String moveNotation, String capturedNotation) {
        if (capturedNotation != null) {
            out.println("[RUCH] " + player.getDisplayName() + ": " + moveNotation
                    + " (zbito pion na polu " + capturedNotation + ")");
        } else {
            out.println("[RUCH] " + player.getDisplayName() + ": " + moveNotation);
        }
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
