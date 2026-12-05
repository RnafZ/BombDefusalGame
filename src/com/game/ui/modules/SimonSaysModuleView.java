package com.game.ui.modules;

import com.game.core.SoundManager;
import com.game.modules.ActionResult;
import com.game.modules.SimonSaysModule;
import com.game.modules.SimonSaysModule.SimonColor;
import com.game.ui.Resources;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Tampilan modul Simon Says: empat kotak warna. Urutan kedipan diputar otomatis, lalu diulang
 * bila pemain diam atau baru saja membuat kesalahan. Input diabaikan selama kedipan berlangsung.
 */
public class SimonSaysModuleView extends ModuleView {
    private static final long FLASH_ON_MILLIS = 500;
    private static final long FLASH_STEP_MILLIS = 750;
    private static final long FIRST_PLAY_DELAY_MILLIS = 700;
    private static final long IDLE_REPLAY_MILLIS = 6000;
    private static final long STRIKE_REPLAY_MILLIS = 1200;
    private static final long STAGE_REPLAY_MILLIS = 1000;
    private static final long PRESS_FLASH_MILLIS = 250;

    private static final Map<SimonColor, String> NORMAL_FILES = new EnumMap<>(SimonColor.class);

    static {
        NORMAL_FILES.put(SimonColor.RED, "ss02_quadrant_red.png");
        NORMAL_FILES.put(SimonColor.BLUE, "ss03_quadrant_blue.png");
        NORMAL_FILES.put(SimonColor.YELLOW, "ss04_quadrant_yellow.png");
        NORMAL_FILES.put(SimonColor.GREEN, "ss05_quadrant_green.png");
    }

    private final SimonSaysModule module;
    private final Map<SimonColor, ImageView> quadrants = new EnumMap<>(SimonColor.class);
    private final Map<SimonColor, Image> normalImages = new EnumMap<>(SimonColor.class);
    private final Map<SimonColor, Image> litImages = new EnumMap<>(SimonColor.class);
    private final List<ImageView> stageLeds;
    private final PauseTransition replayTimer = new PauseTransition();
    private Timeline sequenceTimeline;
    private boolean flashing;

    public SimonSaysModuleView(SimonSaysModule module, Rectangle2D slot) {
        super(module, slot);
        this.module = module;
        this.stageLeds = createStageLeds(SimonSaysModule.STAGE_COUNT);

        Rectangle2D area = contentArea();
        double side = Math.min(area.getWidth(), area.getHeight()) / 2;
        double originX = area.getMinX() + (area.getWidth() - 2 * side) / 2;
        double originY = area.getMinY() + (area.getHeight() - 2 * side) / 2;

        // Susunan: merah kiri-atas, biru kanan-atas, kuning kiri-bawah, hijau kanan-bawah.
        addQuadrant(SimonColor.RED, originX, originY, side);
        addQuadrant(SimonColor.BLUE, originX + side, originY, side);
        addQuadrant(SimonColor.YELLOW, originX, originY + side, side);
        addQuadrant(SimonColor.GREEN, originX + side, originY + side, side);

        replayTimer.setOnFinished(event -> {
            if (module.isInteractive()) {
                playSequence();
            }
        });
        scheduleReplay(FIRST_PLAY_DELAY_MILLIS);
    }

    private void addQuadrant(SimonColor color, double x, double y, double side) {
        String name = color.name().toLowerCase();
        normalImages.put(color, Resources.loadImage(imagePath(NORMAL_FILES.get(color)), side * 1.5));
        litImages.put(color, Resources.loadImage(imagePath("ss06_illumination_" + name + ".png"), side * 1.5));

        ImageView view = Resources.createImageView(imagePath(NORMAL_FILES.get(color)), side);
        view.relocate(x, y);
        view.setCursor(Cursor.HAND);
        view.setOnMousePressed(event -> onQuadrantPressed(color));
        quadrants.put(color, view);
        addContent(view);
    }

    private void onQuadrantPressed(SimonColor color) {
        if (flashing || !module.isInteractive()) {
            return;
        }
        replayTimer.stop();
        flashBriefly(color);

        int stageBefore = module.getStage();
        ActionResult result = module.press(color);
        handleResult(result);
        // Tekanan benar -> press. Salah/selesai diputar oleh BombPanelView (strike/solved) tanpa press.
        if (result == ActionResult.PROGRESS) {
            SoundManager.playPress();
        }
        updateStageLeds(stageLeds, module.isSolved() ? SimonSaysModule.STAGE_COUNT : module.getStage());

        if (result == ActionResult.STRIKE) {
            scheduleReplay(STRIKE_REPLAY_MILLIS);
        } else if (result == ActionResult.PROGRESS) {
            scheduleReplay(module.getStage() != stageBefore ? STAGE_REPLAY_MILLIS : IDLE_REPLAY_MILLIS);
        }
    }

    private void flashBriefly(SimonColor color) {
        setLit(color, true);
        PauseTransition off = new PauseTransition(Duration.millis(PRESS_FLASH_MILLIS));
        off.setOnFinished(event -> setLit(color, false));
        off.play();
    }

    private void setLit(SimonColor color, boolean lit) {
        quadrants.get(color).setImage(lit ? litImages.get(color) : normalImages.get(color));
    }

    private void scheduleReplay(long delayMillis) {
        replayTimer.stop();
        replayTimer.setDuration(Duration.millis(delayMillis));
        replayTimer.playFromStart();
    }

    /** Memutar urutan kedipan tahap saat ini, satu warna demi satu warna. */
    private void playSequence() {
        stopSequence();
        flashing = true;
        List<KeyFrame> frames = new ArrayList<>();
        long time = 0;
        for (SimonColor color : module.getCurrentSequence()) {
            frames.add(new KeyFrame(Duration.millis(time), event -> {
                setLit(color, true);
                SoundManager.playBeep();
            }));
            frames.add(new KeyFrame(Duration.millis(time + FLASH_ON_MILLIS), event -> setLit(color, false)));
            time += FLASH_STEP_MILLIS;
        }
        frames.add(new KeyFrame(Duration.millis(time), event -> {
            flashing = false;
            scheduleReplay(IDLE_REPLAY_MILLIS);
        }));
        sequenceTimeline = new Timeline(frames.toArray(new KeyFrame[0]));
        sequenceTimeline.play();
    }

    private void stopSequence() {
        if (sequenceTimeline != null) {
            sequenceTimeline.stop();
            sequenceTimeline = null;
        }
        for (SimonColor color : SimonColor.values()) {
            setLit(color, false);
        }
        flashing = false;
    }

    @Override
    public void dispose() {
        replayTimer.stop();
        stopSequence();
        super.dispose();
    }
}
