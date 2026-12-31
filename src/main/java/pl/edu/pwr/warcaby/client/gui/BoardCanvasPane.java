package pl.edu.pwr.warcaby.client.gui;

import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Position;

/**
 * Skalowalny komponent graficzny JavaFX renderujący planszę 8x8, figury (piony i damki),
 * oznaczenia współrzędnych (A–H, 1–8) oraz podświetlenia możliwych ruchów.
 * Automatycznie dopasowuje rozmiar pól i figur do aktualnego rozmiaru okna.
 */
public class BoardCanvasPane {
    private static final double DEFAULT_TILE_SIZE = 44.0;
    private static final double MIN_TILE_SIZE = 30.0;
    private static final double LABEL_RATIO = 0.35;
    private static final double FRAME_PADDING = 32.0;

    private static final Color LIGHT_SQUARE = Color.web("#F0D9B5");
    private static final Color DARK_SQUARE = Color.web("#B58863");
    private static final Color LAST_MOVE_HIGHLIGHT = Color.web("#CDD26A");
    private static final Color SELECTED_HIGHLIGHT = Color.web("#F5B041");
    private static final Color LEGAL_TARGET_HIGHLIGHT = Color.web("#58A65C");
    private static final Color MOVABLE_RING = Color.web("#2ECC71");
    private static final Color WHITE_PIECE_FILL = Color.web("#FAF8F2");
    private static final Color WHITE_PIECE_STROKE = Color.web("#4A3F35");
    private static final Color BLACK_PIECE_FILL = Color.web("#262626");
    private static final Color BLACK_PIECE_STROKE = Color.web("#D6CBBF");
    private static final Color KING_CROWN_COLOR = Color.web("#F1C40F");

    private final StackPane viewport;
    private final GridPane gridPane;
    private final Consumer<Position> squareClickHandler;
    private double tileSize = DEFAULT_TILE_SIZE;
    private double labelSize = Math.round(DEFAULT_TILE_SIZE * LABEL_RATIO);
    private GuiBoardState lastRenderedState;

    public BoardCanvasPane(Consumer<Position> squareClickHandler) {
        this.squareClickHandler = Objects.requireNonNull(squareClickHandler, "Obsługa kliknięć nie może być null");
        this.gridPane = new GridPane();
        this.gridPane.setAlignment(Pos.CENTER);

        StackPane boardFrame = new StackPane(gridPane);
        boardFrame.setAlignment(Pos.CENTER);
        boardFrame.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        boardFrame.setStyle("-fx-background-color: #3E2723; -fx-padding: 12; -fx-background-radius: 10;");

        this.viewport = new StackPane(boardFrame);
        this.viewport.setAlignment(Pos.CENTER);
        this.viewport.setMinSize(0.0, 0.0);
        this.viewport.layoutBoundsProperty().addListener((obs, oldVal, newVal) -> recalculateScale());
    }

    public Node getNode() {
        return viewport;
    }

    public void refresh(GuiBoardState state) {
        this.lastRenderedState = state;
        renderBoard(state);
    }

    public void recalculateScale() {
        double width = viewport.getLayoutBounds().getWidth();
        double height = viewport.getLayoutBounds().getHeight();
        if (width <= 0.0 || height <= 0.0) {
            return;
        }
        double available = Math.max(0.0, Math.min(width, height) - FRAME_PADDING);
        double computedTile = Math.max(MIN_TILE_SIZE,
                Math.floor(available / (Board.SIZE + 2.0 * LABEL_RATIO)));
        if (Math.abs(computedTile - tileSize) >= 1.0) {
            tileSize = computedTile;
            labelSize = Math.max(16.0, Math.round(tileSize * LABEL_RATIO));
            if (lastRenderedState != null) {
                renderBoard(lastRenderedState);
            }
        }
    }

    private void renderBoard(GuiBoardState state) {
        gridPane.getChildren().clear();
        boolean flipped = state.isBoardFlipped();
        Set<Position> movablePieces = state.getMovablePieces();
        Set<Position> highlightedTargets = state.getHighlightedDestinations();
        Position selected = state.getSelectedPosition().orElse(null);

        for (int visualCol = 0; visualCol < Board.SIZE; visualCol++) {
            int boardCol = flipped ? (Board.SIZE - 1 - visualCol) : visualCol;
            String colText = String.valueOf((char) ('A' + boardCol));
            gridPane.add(createAxisLabel(colText, tileSize, labelSize), visualCol + 1, 0);
            gridPane.add(createAxisLabel(colText, tileSize, labelSize), visualCol + 1, Board.SIZE + 1);
        }

        for (int visualRow = 0; visualRow < Board.SIZE; visualRow++) {
            int boardRow = flipped ? visualRow : (Board.SIZE - 1 - visualRow);
            String rowText = String.valueOf(boardRow + 1);
            gridPane.add(createAxisLabel(rowText, labelSize, tileSize), 0, visualRow + 1);
            gridPane.add(createAxisLabel(rowText, labelSize, tileSize), Board.SIZE + 1, visualRow + 1);

            for (int visualCol = 0; visualCol < Board.SIZE; visualCol++) {
                int boardCol = flipped ? (Board.SIZE - 1 - visualCol) : visualCol;
                Position pos = new Position(boardRow, boardCol);
                boolean isSelected = pos.equals(selected);
                boolean isTarget = highlightedTargets.contains(pos);
                boolean isMovable = movablePieces.contains(pos);
                boolean isLastMove = state.isLastMoveSquare(pos);

                StackPane tile = createTile(pos, state.getCell(pos),
                        isSelected, isTarget, isMovable, isLastMove);
                gridPane.add(tile, visualCol + 1, visualRow + 1);
            }
        }
    }

    private StackPane createTile(Position position, char pieceChar, boolean isSelected,
                                 boolean isTarget, boolean isMovable, boolean isLastMove) {
        StackPane tile = new StackPane();
        tile.setPrefSize(tileSize, tileSize);

        Rectangle background = new Rectangle(tileSize, tileSize);
        background.setFill(resolveTileColor(position, isSelected, isTarget, isLastMove));
        tile.getChildren().add(background);

        if (isTarget) {
            Circle targetDot = new Circle(tileSize * 0.17);
            targetDot.setFill(Color.web("#E8F8E8", 0.85));
            targetDot.setStroke(Color.web("#1E6B28"));
            targetDot.setStrokeWidth(Math.max(1.5, tileSize * 0.03));
            tile.getChildren().add(targetDot);
        }

        if (pieceChar != '.') {
            tile.getChildren().add(createPieceNode(pieceChar, isMovable, isSelected));
        }

        if (position.isDarkSquare()) {
            tile.setOnMouseClicked(event -> squareClickHandler.accept(position));
        }
        return tile;
    }

    private Color resolveTileColor(Position position, boolean isSelected,
                                   boolean isTarget, boolean isLastMove) {
        if (!position.isDarkSquare()) {
            return LIGHT_SQUARE;
        }
        if (isSelected) {
            return SELECTED_HIGHLIGHT;
        }
        if (isTarget) {
            return LEGAL_TARGET_HIGHLIGHT;
        }
        if (isLastMove) {
            return LAST_MOVE_HIGHLIGHT;
        }
        return DARK_SQUARE;
    }

    private StackPane createPieceNode(char pieceChar, boolean isMovable, boolean isSelected) {
        StackPane piecePane = new StackPane();
        boolean isWhite = pieceChar == 'w' || pieceChar == 'W';
        boolean isKing = pieceChar == 'W' || pieceChar == 'B';

        if (isMovable || isSelected) {
            Circle halo = new Circle(tileSize * 0.42);
            halo.setFill(Color.TRANSPARENT);
            halo.setStroke(isSelected ? Color.web("#FFFFFF") : MOVABLE_RING);
            halo.setStrokeWidth(Math.max(2.0, tileSize * 0.05));
            piecePane.getChildren().add(halo);
        }

        Circle disc = new Circle(tileSize * 0.36);
        disc.setFill(isWhite ? WHITE_PIECE_FILL : BLACK_PIECE_FILL);
        disc.setStroke(isWhite ? WHITE_PIECE_STROKE : BLACK_PIECE_STROKE);
        disc.setStrokeWidth(Math.max(1.5, tileSize * 0.035));

        Circle innerRing = new Circle(tileSize * 0.27);
        innerRing.setFill(Color.TRANSPARENT);
        innerRing.setStroke(isKing ? KING_CROWN_COLOR : (isWhite ? Color.web("#CFC6B8") : Color.web("#4D4D4D")));
        innerRing.setStrokeWidth(isKing ? Math.max(1.5, tileSize * 0.035) : Math.max(1.0, tileSize * 0.022));

        piecePane.getChildren().addAll(disc, innerRing);

        if (isKing) {
            Text crown = new Text("♛");
            crown.setFont(Font.font("System", FontWeight.BOLD, Math.max(12.0, tileSize * 0.36)));
            crown.setFill(KING_CROWN_COLOR);
            crown.setStroke(Color.web("#7D5A00"));
            crown.setStrokeWidth(0.8);
            piecePane.getChildren().add(crown);
        }

        return piecePane;
    }

    private Label createAxisLabel(String text, double width, double height) {
        Label label = new Label(text);
        label.setPrefSize(width, height);
        label.setAlignment(Pos.CENTER);
        label.setTextFill(Color.web("#F0D9B5"));
        label.setFont(Font.font("System", FontWeight.BOLD, Math.max(10.0, tileSize * 0.19)));
        return label;
    }
}
