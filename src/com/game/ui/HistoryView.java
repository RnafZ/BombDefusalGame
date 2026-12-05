package com.game.ui;

import com.game.core.TimeController;
import com.game.storage.GameHistoryRepository;
import com.game.storage.GameRecord;
import com.game.storage.HistoryStats;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Halaman riwayat permainan. Membaca file riwayat lewat {@link GameHistoryRepository}
 * (FileReader) dan menampilkannya dari yang terbaru. Tombol CLEAR HISTORY meminta konfirmasi
 * dengan menekannya dua kali agar riwayat tidak terhapus tanpa sengaja.
 */
public class HistoryView extends StackPane {
    private static final double DESIGN_WIDTH = 1280;
    private static final double DESIGN_HEIGHT = 720;
    private static final double PANEL_WIDTH = 780;
    private static final double SCROLL_HEIGHT = 210;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final double[] COLUMN_WIDTHS = {200, 130, 110, 90, 110};
    private static final String CLEAR_TEXT = "CLEAR HISTORY";
    private static final String CONFIRM_TEXT = "CONFIRM CLEAR?";

    private final GameHistoryRepository repository;
    private final VBox rowsBox = new VBox(4);
    private final Label summaryLabel = new Label();
    private final Label messageLabel = new Label();
    private final Button clearButton = new Button(CLEAR_TEXT);
    private final PauseTransition confirmTimeout = new PauseTransition(Duration.seconds(3));
    private boolean awaitingConfirmation;

    public HistoryView(GameHistoryRepository repository, Runnable onBack) {
        this.repository = repository;
        getStyleClass().add("history-root");
        getStylesheets().add(Resources.loadStylesheet(Resources.HISTORY_CSS));

        getChildren().addAll(
                new CoverImageView(Resources.loadImage(Resources.MAIN_MENU_BACKGROUND)),
                new ScaledCanvas(DESIGN_WIDTH, DESIGN_HEIGHT, createForeground(onBack)));
        confirmTimeout.setOnFinished(event -> resetClearButton());
        reload();
    }

    private StackPane createForeground(Runnable onBack) {
        Label title = new Label("MISSION HISTORY");
        title.getStyleClass().add("history-title");
        summaryLabel.getStyleClass().add("history-summary");

        ScrollPane scrollPane = new ScrollPane(rowsBox);
        scrollPane.getStyleClass().add("history-scroll");
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPrefHeight(SCROLL_HEIGHT);
        scrollPane.setMinHeight(SCROLL_HEIGHT);
        scrollPane.setMaxHeight(SCROLL_HEIGHT);
        rowsBox.getStyleClass().add("history-rows");

        messageLabel.getStyleClass().add("history-message");

        VBox panel = new VBox(10, title, summaryLabel, createHeaderRow(), scrollPane, messageLabel);
        panel.getStyleClass().add("history-panel");
        panel.setPrefWidth(PANEL_WIDTH);
        panel.setMaxWidth(PANEL_WIDTH);

        Button backButton = new Button("BACK");
        backButton.getStyleClass().add("primary-button");
        backButton.setPrefSize(220, 56);
        backButton.setOnAction(event -> onBack.run());

        clearButton.getStyleClass().add("secondary-button");
        clearButton.setPrefSize(240, 56);
        clearButton.setOnAction(event -> onClearClicked());

        HBox buttons = new HBox(16, backButton, clearButton);
        buttons.setAlignment(Pos.CENTER);
        buttons.getStyleClass().add("result-buttons");

        VBox column = new VBox(14, panel, buttons);
        column.setAlignment(Pos.CENTER);
        column.setTranslateY(10);

        StackPane foreground = new StackPane(column);
        foreground.setAlignment(Pos.CENTER);
        return foreground;
    }

    private HBox createHeaderRow() {
        HBox header = new HBox(
                cell("DATE", COLUMN_WIDTHS[0], "history-header"),
                cell("RESULT", COLUMN_WIDTHS[1], "history-header"),
                cell("TIME LEFT", COLUMN_WIDTHS[2], "history-header"),
                cell("STRIKES", COLUMN_WIDTHS[3], "history-header"),
                cell("MODULES", COLUMN_WIDTHS[4], "history-header"));
        header.getStyleClass().add("history-header-row");
        return header;
    }

    private HBox createRow(GameRecord record) {
        String resultStyle = record.isWin() ? "history-win" : "history-lose";
        HBox row = new HBox(
                cell(record.playedAt().format(DATE_FORMAT), COLUMN_WIDTHS[0], "history-cell"),
                cell(record.endCause().getShortLabel(), COLUMN_WIDTHS[1], "history-cell", resultStyle),
                cell(TimeController.formatTime(record.timeRemainingSeconds()), COLUMN_WIDTHS[2], "history-cell"),
                cell(record.strikes() + "/3", COLUMN_WIDTHS[3], "history-cell"),
                cell(record.solvedModules() + "/" + record.totalModules(), COLUMN_WIDTHS[4], "history-cell"));
        row.getStyleClass().add("history-row");
        return row;
    }

    private Label cell(String text, double width, String... styleClasses) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styleClasses);
        label.setPrefWidth(width);
        label.setMinWidth(width);
        return label;
    }

    /** Membaca ulang file riwayat dan memperbarui daftar, ringkasan, dan pesan. */
    private void reload() {
        rowsBox.getChildren().clear();
        messageLabel.setText("");
        try {
            List<GameRecord> records = repository.readAll();
            HistoryStats stats = HistoryStats.of(records);
            summaryLabel.setText(String.format("GAMES %d     WINS %d     LOSSES %d     BEST %s",
                    stats.totalGames(), stats.wins(), stats.losses(),
                    stats.hasBestTime() ? TimeController.formatTime(stats.bestRemainingSeconds()) : "--:--"));
            // Yang terbaru di atas.
            for (int i = records.size() - 1; i >= 0; i--) {
                rowsBox.getChildren().add(createRow(records.get(i)));
            }
            clearButton.setDisable(records.isEmpty());
            if (records.isEmpty()) {
                messageLabel.setText("Belum ada riwayat permainan.");
            }
        } catch (IOException e) {
            summaryLabel.setText("");
            clearButton.setDisable(true);
            messageLabel.setText("Riwayat tidak dapat dibaca: " + e.getMessage());
        }
    }

    private void onClearClicked() {
        if (!awaitingConfirmation) {
            awaitingConfirmation = true;
            clearButton.setText(CONFIRM_TEXT);
            confirmTimeout.playFromStart();
            return;
        }
        confirmTimeout.stop();
        resetClearButton();
        try {
            repository.clear();
        } catch (IOException e) {
            messageLabel.setText("Riwayat tidak dapat dihapus: " + e.getMessage());
            return;
        }
        reload();
    }

    private void resetClearButton() {
        awaitingConfirmation = false;
        clearButton.setText(CLEAR_TEXT);
    }
}
