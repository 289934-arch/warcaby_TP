package pl.edu.pwr.warcaby.client.gui;

import java.util.List;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import pl.edu.pwr.warcaby.client.ClientMain;

/**
 * Aplikacja JavaFX uruchamiająca graficzny interfejs klienta Warcabów.
 */
public class CheckersGuiApp extends Application {
    private static final double TARGET_WIDTH = 1000.0;
    private static final double TARGET_HEIGHT = 680.0;
    private static final double TITLE_BAR_MARGIN = 44.0;

    private CheckersGuiView guiView;

    @Override
    public void start(Stage primaryStage) {
        List<String> rawParams = getParameters().getRaw();
        String host = rawParams.isEmpty() ? ClientMain.DEFAULT_HOST : rawParams.get(0);
        int port = ClientMain.DEFAULT_PORT;
        if (rawParams.size() > 1) {
            try {
                port = Integer.parseInt(rawParams.get(1));
            } catch (NumberFormatException ignored) {
                port = ClientMain.DEFAULT_PORT;
            }
        }

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double maxSceneWidth = Math.max(640.0, screenBounds.getWidth() * 0.92);
        double maxSceneHeight = Math.max(460.0, (screenBounds.getHeight() - TITLE_BAR_MARGIN) * 0.92);
        double initialWidth = Math.min(TARGET_WIDTH, maxSceneWidth);
        double initialHeight = Math.min(TARGET_HEIGHT, maxSceneHeight);

        guiView = new CheckersGuiView(host, port);
        Scene scene = new Scene(guiView.getRoot(), initialWidth, initialHeight);
        primaryStage.setTitle("Warcaby klasyczne 8x8 — Iteracja 2");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(Math.min(640.0, screenBounds.getWidth() * 0.85));
        primaryStage.setMinHeight(Math.min(480.0, screenBounds.getHeight() * 0.80));

        double posX = screenBounds.getMinX() + Math.max(0.0, (screenBounds.getWidth() - initialWidth) / 2.0);
        double posY = screenBounds.getMinY()
                + Math.max(8.0, (screenBounds.getHeight() - initialHeight - TITLE_BAR_MARGIN) / 2.0);
        primaryStage.setX(posX);
        primaryStage.setY(posY);

        primaryStage.setOnCloseRequest(event -> guiView.shutdown());
        primaryStage.show();
        Platform.runLater(guiView::refreshLayout);
    }

    @Override
    public void stop() {
        if (guiView != null) {
            guiView.shutdown();
        }
    }

    public static void launchApp(String... args) {
        launch(args);
    }
}
