package com.game.ui;

import com.game.core.Bomb;
import com.game.core.GameController;
import com.game.core.SoundManager;
import com.game.core.TimeController;
import com.game.modules.GameModule;
import com.game.ui.modules.ModuleView;
import com.game.ui.modules.ModuleViewFactory;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;

/**
 * Tampilan panel utama bom: background, timer di slot tengah-atas, informasi bom di kiri bawah,
 * dan empat modul pada slot yang tersisa. Seluruh isi disusun pada kanvas berukuran gambar panel
 * lalu diskalakan oleh {@link ScaledCanvas}.
 */
public class BombPanelView extends StackPane {
    private final GameController gameController;
    private final Label timerLabel = new Label();
    private final BombInfoView infoView;
    private final List<ModuleView> moduleViews = new ArrayList<>();

    public BombPanelView(GameController gameController) {
        this.gameController = gameController;
        Bomb bomb = gameController.getCurrentBomb();

        getStyleClass().add("panel-root");
        getStylesheets().add(Resources.loadStylesheet(Resources.BOMB_PANEL_CSS));

        Pane canvasContent = new Pane();
        ImageView background = new ImageView(Resources.loadImage(Resources.BOMB_PANEL_BACKGROUND));
        background.setMouseTransparent(true);
        infoView = new BombInfoView(bomb);
        canvasContent.getChildren().addAll(background, createTimerLabel(), infoView);

        // Modul ke-i mengisi slot ke-i; urutan modul sudah acak sejak sesi dibuat.
        List<GameModule> modules = bomb.getModules();
        for (int i = 0; i < modules.size() && i < PanelLayout.MODULE_SLOTS.size(); i++) {
            ModuleView view = ModuleViewFactory.create(modules.get(i), PanelLayout.MODULE_SLOTS.get(i));
            moduleViews.add(view);
            canvasContent.getChildren().add(view);
        }

        getChildren().add(new ScaledCanvas(PanelLayout.WIDTH, PanelLayout.HEIGHT, canvasContent));

        // Callback ini dilepas lagi di dispose().
        timerLabel.setText(TimeController.formatTime(gameController.getTimerController().getRemainingSeconds()));
        gameController.setOnTickCallback(seconds -> timerLabel.setText(TimeController.formatTime(seconds)));
        // Suara strike dan solved dipicu dari callback ini karena dipanggil tepat satu kali per kejadian
        // (markSolved dan addStrike sudah menjaga duplikasi), bukan dari refresh tampilan.
        gameController.setOnStrikeCallback(strikes -> {
            infoView.setStrikes(strikes);
            // Strike terakhir langsung disusul ledakan; suara explosion berdiri sendiri.
            if (strikes < Bomb.MAX_STRIKES) {
                SoundManager.playStrike();
            }
        });
        gameController.setOnModuleSolvedCallback(() -> {
            infoView.setSolvedCount(bomb.getSolvedModuleCount());
            // Modul terakhir langsung disusul defuse; suara defuse berdiri sendiri.
            if (!bomb.areAllModulesSolved()) {
                SoundManager.playSolved();
            }
        });
    }

    /** Label timer persis menutupi slot timer pada gambar panel. */
    private Label createTimerLabel() {
        timerLabel.getStyleClass().add("timer-label");
        timerLabel.setAlignment(Pos.CENTER);
        timerLabel.setLayoutX(PanelLayout.TIMER_SLOT.getMinX());
        timerLabel.setLayoutY(PanelLayout.TIMER_SLOT.getMinY());
        timerLabel.setPrefSize(PanelLayout.TIMER_SLOT.getWidth(), PanelLayout.TIMER_SLOT.getHeight());
        return timerLabel;
    }

    /** Melepas callback ke controller dan menghentikan animasi semua modul. */
    public void dispose() {
        gameController.setOnTickCallback(null);
        gameController.setOnStrikeCallback(null);
        gameController.setOnModuleSolvedCallback(null);
        moduleViews.forEach(ModuleView::dispose);
    }
}
