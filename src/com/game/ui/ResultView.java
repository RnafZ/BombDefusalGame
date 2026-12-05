package com.game.ui;

import com.game.core.GameSession;
import com.game.core.TimeController;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Result Screen: status menang atau kalah, waktu tersisa, strike, dan modul yang selesai,
 * ditambah tombol untuk main lagi, membuka riwayat, atau kembali ke Main Menu.
 * Background dipilih dari hasil sesi; view ini hanya membaca {@link GameSession}.
 */
public class ResultView extends StackPane {
    private static final double DESIGN_WIDTH = 1280;
    private static final double DESIGN_HEIGHT = 720;
    private static final double PANEL_WIDTH = 560;

    private final GameSession session;

    /**
     * @param saveError pesan kesalahan jika riwayat gagal disimpan, atau null jika berhasil
     */
    public ResultView(GameSession session, String saveError,
                      Runnable onPlayAgain, Runnable onHistory, Runnable onMainMenu) {
        this.session = session;
        getStyleClass().add("result-root");
        getStylesheets().add(Resources.loadStylesheet(Resources.RESULT_CSS));

        String background = session.isWin()
                ? Resources.RESULT_SUCCESS_BACKGROUND : Resources.RESULT_FAILED_BACKGROUND;
        getChildren().addAll(
                new CoverImageView(Resources.loadImage(background)),
                new ScaledCanvas(DESIGN_WIDTH, DESIGN_HEIGHT,
                        createForeground(saveError, onPlayAgain, onHistory, onMainMenu)));
    }

    private StackPane createForeground(String saveError,
                                       Runnable onPlayAgain, Runnable onHistory, Runnable onMainMenu) {
        Label title = new Label(session.getEndCause().getTitle());
        title.getStyleClass().addAll("result-title",
                session.isWin() ? "result-title-success" : "result-title-failed");

        Label subtitle = new Label(session.getEndReason());
        subtitle.getStyleClass().add("result-subtitle");

        VBox column = new VBox(16, title, subtitle, createStatsPanel(), createButtons(onPlayAgain, onHistory, onMainMenu));
        column.setAlignment(Pos.CENTER);
        column.setTranslateY(14);

        if (saveError != null) {
            Label warning = new Label("Riwayat gagal disimpan: " + saveError);
            warning.getStyleClass().add("result-warning");
            column.getChildren().add(warning);
        }

        StackPane foreground = new StackPane(column);
        foreground.setAlignment(Pos.CENTER);
        return foreground;
    }

    private VBox createStatsPanel() {
        Label modules = new Label("MODULES   " + String.join("  \u00b7  ", session.getModuleNames()));
        modules.getStyleClass().add("result-modules");
        modules.setWrapText(true);
        modules.setMaxWidth(PANEL_WIDTH - 48);

        VBox panel = new VBox(10,
                createStatRow("TIME REMAINING", TimeController.formatTime(session.getFinalTimeRemaining())),
                createStatRow("STRIKES", session.getFinalStrikes() + " / 3"),
                createStatRow("MODULES SOLVED", session.getSolvedModules() + " / " + session.getModuleCount()),
                modules);
        panel.getStyleClass().add("result-panel");
        panel.setMaxWidth(PANEL_WIDTH);
        panel.setPrefWidth(PANEL_WIDTH);
        return panel;
    }

    private HBox createStatRow(String caption, String value) {
        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("stat-caption");
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(captionLabel, spacer, valueLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private HBox createButtons(Runnable onPlayAgain, Runnable onHistory, Runnable onMainMenu) {
        Button playAgain = new Button("PLAY AGAIN");
        playAgain.getStyleClass().add("primary-button");
        playAgain.setPrefSize(250, 60);
        playAgain.setDefaultButton(true);
        playAgain.setOnAction(event -> onPlayAgain.run());

        Button history = new Button("HISTORY");
        history.getStyleClass().add("secondary-button");
        history.setPrefSize(190, 60);
        history.setOnAction(event -> onHistory.run());

        Button mainMenu = new Button("MAIN MENU");
        mainMenu.getStyleClass().add("secondary-button");
        mainMenu.setPrefSize(190, 60);
        mainMenu.setOnAction(event -> onMainMenu.run());

        HBox buttons = new HBox(16, playAgain, history, mainMenu);
        buttons.setAlignment(Pos.CENTER);
        buttons.getStyleClass().add("result-buttons");
        return buttons;
    }
}
