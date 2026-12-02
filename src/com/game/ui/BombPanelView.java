package com.game.ui;

import com.game.core.GameController;
import com.game.core.TimeController;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

public class BombPanelView extends StackPane {
    private final GameController gameController;
    private final Label timerLabel = new Label();

    public BombPanelView(GameController gameController) {
        this.gameController = gameController;

        getStyleClass().add("panel-root");
        getStylesheets().add(Resources.loadStylesheet(Resources.BOMB_PANEL_CSS));

        Pane canvasContent = new Pane();
        ImageView background = new ImageView(Resources.loadImage(Resources.BOMB_PANEL_BACKGROUND));
        background.setMouseTransparent(true);
        canvasContent.getChildren().addAll(background, createTimerLabel());

        getChildren().add(new ScaledCanvas(PanelLayout.WIDTH, PanelLayout.HEIGHT, canvasContent));

        // timer menyetel ulang teks lewat callback; callback dilepas lagi di dispose()
        timerLabel.setText(TimeController.formatTime(gameController.getTimerController().getRemainingSeconds()));
        gameController.setOnTickCallback(seconds -> timerLabel.setText(TimeController.formatTime(seconds)));
    }

    // label timer persis menutupi slot timer pada gambar panel
    private Label createTimerLabel() {
        timerLabel.getStyleClass().add("timer-label");
        timerLabel.setAlignment(Pos.CENTER);
        timerLabel.setLayoutX(PanelLayout.TIMER_SLOT.getMinX());
        timerLabel.setLayoutY(PanelLayout.TIMER_SLOT.getMinY());
        timerLabel.setPrefSize(PanelLayout.TIMER_SLOT.getWidth(), PanelLayout.TIMER_SLOT.getHeight());
        return timerLabel;
    }

    // melepas callback ke controller agar view lama tidak lagi menerima event
    public void dispose() {
        gameController.setOnTickCallback(null);
        gameController.setOnStrikeCallback(null);
    }
}