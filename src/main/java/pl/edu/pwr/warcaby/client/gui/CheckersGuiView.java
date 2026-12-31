package pl.edu.pwr.warcaby.client.gui;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import pl.edu.pwr.warcaby.client.GameView;
import pl.edu.pwr.warcaby.client.NetworkClient;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;
import pl.edu.pwr.warcaby.protocol.GameMode;

/**
 * Graficzny interfejs użytkownika (JavaFX) implementujący {@link GameView}.
 * Umożliwia wybór trybu gry (PvP lub Bot), wizualizację planszy, podświetlanie
 * legalnych ruchów, sterowanie myszką, poddanie partii oraz podgląd historii zdarzeń.
 */
public class CheckersGuiView implements GameView {
    private static final String MODE_PVP = "Gra z graczem (PvP)";
    private static final String MODE_BOT_WHITE = "Gra z botem (Białe)";
    private static final String MODE_BOT_BLACK = "Gra z botem (Czarne)";

    private final GuiBoardState boardState;
    private final BoardCanvasPane boardPane;
    private final BorderPane root;

    private final TextField hostField;
    private final TextField portField;
    private final ComboBox<String> modeBox;
    private final Button connectButton;
    private final Button resignButton;

    private final Label statusBanner;
    private final Label colorLabel;
    private final Label turnLabel;
    private final Label pieceCountLabel;
    private final ListView<String> logListView;

    private NetworkClient networkClient;

    public CheckersGuiView(String initialHost, int initialPort) {
        this.boardState = new GuiBoardState();
        this.boardPane = new BoardCanvasPane(this::onSquareClicked);
        this.root = new BorderPane();

        this.hostField = new TextField(initialHost);
        this.portField = new TextField(String.valueOf(initialPort));
        this.modeBox = new ComboBox<>();
        this.connectButton = new Button("Połącz / Nowa gra");
        this.resignButton = new Button("Poddaj partię");

        this.statusBanner = new Label("Wybierz tryb gry i kliknij \"Połącz / Nowa gra\".");
        this.colorLabel = new Label("Twój kolor: —");
        this.turnLabel = new Label("Aktualna tura: —");
        this.pieceCountLabel = new Label("Figury — Białe: 0 | Czarne: 0");
        this.logListView = new ListView<>();

        buildLayout();
        boardPane.refresh(boardState);
    }

    public Parent getRoot() {
        return root;
    }

    public void shutdown() {
        if (networkClient != null && networkClient.isConnected()) {
            networkClient.sendQuit();
        }
    }

    public void refreshLayout() {
        root.applyCss();
        root.layout();
        boardPane.recalculateScale();
    }

    private void buildLayout() {
        root.setStyle("-fx-background-color: #2B2118;");
        root.setCenter(createCenterPane());
        root.setRight(createSidePanel());
        root.setTop(createTopBar());
    }

    private FlowPane createTopBar() {
        hostField.setPrefWidth(115);
        portField.setPrefWidth(72);
        modeBox.getItems().addAll(MODE_PVP, MODE_BOT_WHITE, MODE_BOT_BLACK);
        modeBox.setValue(MODE_BOT_WHITE);
        modeBox.setPrefWidth(185);

        connectButton.setStyle("-fx-background-color: #2E7D32; -fx-text-fill: white; -fx-font-weight: bold;");
        connectButton.setOnAction(event -> connectToServer());

        resignButton.setStyle("-fx-background-color: #C62828; -fx-text-fill: white; -fx-font-weight: bold;");
        resignButton.setDisable(true);
        resignButton.setOnAction(event -> handleResignClick());

        Button exitButton = new Button("Zamknij");
        exitButton.setStyle("-fx-background-color: #546E7A; -fx-text-fill: white; -fx-font-weight: bold;");
        exitButton.setOnAction(event -> handleExitClick());

        Label hostLabel = createLightLabel("Serwer:");
        Label portLabel = createLightLabel("Port:");
        Label modeLabel = createLightLabel("Tryb:");

        FlowPane topBar = new FlowPane(10, 8, hostLabel, hostField, portLabel, portField,
                modeLabel, modeBox, connectButton, resignButton, exitButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPrefWrapLength(960);
        topBar.prefWrapLengthProperty().bind(root.widthProperty().subtract(32));
        topBar.setMinHeight(Region.USE_PREF_SIZE);
        topBar.setPadding(new Insets(12, 16, 12, 16));
        topBar.setStyle("-fx-background-color: #1E1610; -fx-border-color: #4E342E; -fx-border-width: 0 0 1 0;");
        return topBar;
    }

    private VBox createCenterPane() {
        statusBanner.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #FAF0E6;");
        statusBanner.setWrapText(true);
        statusBanner.setMinHeight(Region.USE_PREF_SIZE);

        VBox.setVgrow(boardPane.getNode(), Priority.ALWAYS);
        VBox center = new VBox(12, statusBanner, boardPane.getNode());
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(12));
        center.setMinSize(0.0, 0.0);
        return center;
    }

    private VBox createSidePanel() {
        Label title = new Label("Stan rozgrywki");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #F5CBA7;");

        styleInfoLabel(colorLabel);
        styleInfoLabel(turnLabel);
        styleInfoLabel(pieceCountLabel);

        Label legendTitle = new Label("Podświetlenia:");
        legendTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #F5CBA7; -fx-font-size: 12px;");
        VBox legendBox = new VBox(4,
                createLegendItem("• Zielona obwódka — figury z legalnym ruchem"),
                createLegendItem("• Pomarańczowe pole — zaznaczona figura"),
                createLegendItem("• Zielone pole z kropką — możliwy ruch"),
                createLegendItem("• Złota korona (♛) — damka"));
        legendBox.setMinHeight(Region.USE_PREF_SIZE);

        Label logTitle = new Label("Dziennik zdarzeń");
        logTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #F5CBA7; -fx-font-size: 13px;");

        logListView.setStyle("-fx-control-inner-background: #231A14; -fx-text-fill: #FAF0E6;");
        logListView.setMinHeight(80);
        logListView.setPrefHeight(160);
        VBox.setVgrow(logListView, Priority.ALWAYS);

        VBox side = new VBox(10, title, colorLabel, turnLabel, pieceCountLabel,
                new Separator(), legendTitle, legendBox, new Separator(), logTitle, logListView);
        side.setMinWidth(230);
        side.setPrefWidth(285);
        side.setMaxWidth(340);
        side.setPadding(new Insets(16));
        side.setStyle("-fx-background-color: #1E1610; -fx-border-color: #4E342E; -fx-border-width: 0 0 0 1;");
        return side;
    }

    private void styleInfoLabel(Label label) {
        label.setStyle("-fx-text-fill: #FAF0E6; -fx-font-size: 13px;");
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
    }

    private Label createLegendItem(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #D7CCC8; -fx-font-size: 12px;");
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }

    private Label createLightLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #F0D9B5; -fx-font-weight: bold;");
        return label;
    }

    private void connectToServer() {
        String host = hostField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException ex) {
            appendLog("[BŁĄD] Nieprawidłowy numer portu: " + portField.getText());
            return;
        }

        if (networkClient != null && networkClient.isConnected()) {
            networkClient.sendQuit();
        }

        boardState.reset();
        logListView.getItems().clear();
        boardPane.refresh(boardState);
        updateStatsLabels();

        networkClient = new NetworkClient(this);
        try {
            networkClient.connect(host, port);
            String selectedMode = modeBox.getValue();
            if (MODE_PVP.equals(selectedMode)) {
                networkClient.sendJoin(GameMode.PVP);
            } else if (MODE_BOT_BLACK.equals(selectedMode)) {
                networkClient.sendJoinBot(PieceColor.BLACK);
            } else {
                networkClient.sendJoinBot(PieceColor.WHITE);
            }
            resignButton.setDisable(false);
            statusBanner.setText("Połączono z serwerem " + host + ":" + port + "...");
        } catch (IOException ex) {
            resignButton.setDisable(true);
            statusBanner.setText("Nie udało się połączyć z serwerem.");
            appendLog("[BŁĄD] Połączenie nieudane: " + ex.getMessage());
        }
    }

    private void handleResignClick() {
        if (networkClient != null && networkClient.isConnected() && !boardState.isGameOver()) {
            networkClient.sendResign();
        }
    }

    private void handleExitClick() {
        shutdown();
        Platform.exit();
    }

    private void onSquareClicked(Position position) {
        if (networkClient == null || !networkClient.isConnected()) {
            return;
        }
        Optional<Move> moveOpt = boardState.handleSquareClick(position);
        boardPane.refresh(boardState);
        if (moveOpt.isPresent()) {
            networkClient.sendMove(moveOpt.get().toNotation());
        }
    }

    @Override
    public void onWelcome(PieceColor assignedColor) {
        Platform.runLater(() -> {
            boardState.setMyColor(assignedColor);
            colorLabel.setText("Twój kolor: " + assignedColor.getDisplayName());
            boardPane.refresh(boardState);
            appendLog("Przypisano kolor: " + assignedColor.getDisplayName());
        });
    }

    @Override
    public void onInfo(String message) {
        Platform.runLater(() -> {
            appendLog("[INFO] " + message);
            if (boardState.getCurrentTurn() == null && !boardState.isGameOver()) {
                statusBanner.setText(message);
            }
        });
    }

    @Override
    public void onBoardUpdated(String serializedBoard) {
        Platform.runLater(() -> {
            boardState.updateBoard(serializedBoard);
            boardPane.refresh(boardState);
            updateStatsLabels();
        });
    }

    @Override
    public void onLegalMovesUpdated(Map<Position, List<Position>> legalMoves) {
        Platform.runLater(() -> {
            boardState.updateLegalMoves(legalMoves);
            boardPane.refresh(boardState);
        });
    }

    @Override
    public void onTurnChanged(PieceColor currentTurn) {
        Platform.runLater(() -> {
            boardState.updateTurn(currentTurn);
            boardPane.refresh(boardState);
            if (!boardState.isGameOver()) {
                turnLabel.setText("Aktualna tura: " + currentTurn.getDisplayName());
                if (boardState.isMyTurn()) {
                    String prefix = boardState.isMultiCaptureContinuation()
                            ? "BICIE WIELOKROTNE! Kontynuuj skok ("
                            : "TWOJA TURA (";
                    statusBanner.setText(prefix + currentTurn.getDisplayName() + ")");
                } else {
                    statusBanner.setText("Tura przeciwnika (" + currentTurn.getDisplayName() + ")...");
                }
            }
        });
    }

    @Override
    public void onMoveConfirmed(PieceColor player, String moveNotation, String capturedNotation) {
        onMoveConfirmed(player, moveNotation, capturedNotation, false, false);
    }

    @Override
    public void onMoveConfirmed(PieceColor player, String moveNotation, String capturedNotation,
                                boolean promoted, boolean continuation) {
        Platform.runLater(() -> {
            boardState.recordConfirmedMove(moveNotation, continuation);
            StringBuilder sb = new StringBuilder();
            sb.append(player.getDisplayName()).append(": ").append(moveNotation);
            if (capturedNotation != null) {
                sb.append(" (zbito ").append(capturedNotation).append(')');
            }
            if (promoted) {
                sb.append(" [DAMKA!]");
            }
            if (continuation) {
                sb.append(" [kontynuacja bicia]");
            }
            appendLog(sb.toString());
        });
    }

    @Override
    public void onGameOver(GameOutcome outcome) {
        Platform.runLater(() -> {
            boardState.markGameOver(outcome);
            resignButton.setDisable(true);
            turnLabel.setText("Aktualna tura: Zakończona");
            statusBanner.setText("KONIEC GRY: " + outcome.formatSummary());
            boardPane.refresh(boardState);
            appendLog("=== " + outcome.formatSummary() + " ===");
        });
    }

    @Override
    public void onError(String code, String message) {
        Platform.runLater(() -> {
            statusBanner.setText("Błąd: " + message);
            appendLog("[BŁĄD - " + code + "] " + message);
        });
    }

    @Override
    public void onOpponentLeft() {
        Platform.runLater(() -> {
            resignButton.setDisable(true);
            statusBanner.setText("Przeciwnik opuścił grę.");
            appendLog("[INFO] Przeciwnik opuścił grę.");
        });
    }

    @Override
    public void onDisconnected(String reason) {
        Platform.runLater(() -> {
            resignButton.setDisable(true);
            if (!boardState.isGameOver()) {
                statusBanner.setText("Rozłączono: " + reason);
            }
            appendLog("[ROZŁĄCZONO] " + reason);
        });
    }

    private void updateStatsLabels() {
        int whiteCount = boardState.countPieces(PieceColor.WHITE);
        int blackCount = boardState.countPieces(PieceColor.BLACK);
        pieceCountLabel.setText("Figury — Białe: " + whiteCount + " | Czarne: " + blackCount);
    }

    private void appendLog(String line) {
        logListView.getItems().add(line);
        logListView.scrollTo(logListView.getItems().size() - 1);
    }
}
