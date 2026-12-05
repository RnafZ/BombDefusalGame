package com.game.ui.modules;

import com.game.core.SoundManager;
import com.game.modules.ActionResult;
import com.game.modules.MorseModule;
import com.game.modules.MorseModule.Signal;
import com.game.ui.Resources;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Tampilan modul Morse Code: lampu berkedip mengulang kata, layar frekuensi, dua panah untuk
 * mengganti frekuensi, knob yang ikut berputar, dan tombol TX.
 */
public class MorseModuleView extends ModuleView {
    /** Lama satu satuan sinyal Morse; titik = 1 satuan, garis = 3 satuan. */
    private static final double UNIT_MILLIS = 300;

    private static final double DISPLAY_NATIVE_WIDTH = 1774;
    private static final Rectangle2D DISPLAY_REGION = new Rectangle2D(68, 94, 1638, 680);
    private static final double DIAL_DEGREES_PER_STEP = 24;

    private final MorseModule module;
    private final ImageView lampView;
    private final Image lampOn;
    private final Image lampOff;
    private final ImageView dialView;
    private final Label frequencyLabel = new Label();
    private Timeline signalTimeline;

    public MorseModuleView(MorseModule module, Rectangle2D slot) {
        super(module, slot);
        this.module = module;

        Rectangle2D area = contentArea();

        // Baris atas: lampu di kiri, layar frekuensi di kanan.
        double lampSize = Math.min(area.getHeight() * 0.42, area.getWidth() * 0.30);
        double displayWidth = area.getWidth() - lampSize - 10;
        double displayHeight = displayWidth * DISPLAY_REGION.getHeight() / DISPLAY_REGION.getWidth();
        double topHeight = Math.max(lampSize, displayHeight);

        lampOn = Resources.loadImage(imagePath("mr03_signal_active.png"), lampSize * 1.5);
        lampOff = Resources.loadImage(imagePath("mr03_signal_inactive.png"), lampSize * 1.5);
        lampView = Resources.createImageView(imagePath("mr03_signal_inactive.png"), lampSize);
        lampView.relocate(area.getMinX(), area.getMinY() + (topHeight - lampSize) / 2);
        lampView.setMouseTransparent(true);

        double displayX = area.getMinX() + lampSize + 10;
        double displayY = area.getMinY() + (topHeight - displayHeight) / 2;
        Image displayImage = Resources.loadCroppedImage(
                imagePath("mr02_display_blank.png"), DISPLAY_NATIVE_WIDTH, DISPLAY_REGION, displayWidth);
        ImageView displayView = Resources.createCroppedView(
                displayImage, DISPLAY_NATIVE_WIDTH, DISPLAY_REGION, displayWidth);
        displayView.relocate(displayX, displayY);
        displayView.setMouseTransparent(true);

        frequencyLabel.getStyleClass().add("morse-frequency");
        frequencyLabel.setAlignment(Pos.CENTER);
        frequencyLabel.setPrefSize(displayWidth * 0.8, displayHeight * 0.55);
        frequencyLabel.relocate(displayX + displayWidth * 0.1, displayY + displayHeight * 0.22);
        frequencyLabel.setMouseTransparent(true);

        // Baris bawah: panah kiri, knob, panah kanan, tombol TX.
        double rowTop = area.getMinY() + topHeight + 10;
        double rowHeight = area.getMaxY() - rowTop;
        double itemSize = Math.min(rowHeight, area.getWidth() * 0.30);
        double arrowSize = itemSize * 0.6;
        double gap = 8;
        double total = arrowSize * 2 + itemSize * 2 + gap * 3;
        double fit = Math.min(1, area.getWidth() / total);
        itemSize *= fit;
        arrowSize *= fit;
        gap *= fit;
        total = arrowSize * 2 + itemSize * 2 + gap * 3;

        double x = area.getMinX() + (area.getWidth() - total) / 2;
        double centerY = rowTop + rowHeight / 2;

        ImageView leftArrow = createArrow(x, centerY, arrowSize, false);
        x += arrowSize + gap;
        dialView = Resources.createImageView(imagePath("mr05_frequency_dial.png"), itemSize);
        dialView.relocate(x, centerY - itemSize / 2);
        dialView.setMouseTransparent(true);
        x += itemSize + gap;
        ImageView rightArrow = createArrow(x, centerY, arrowSize, true);
        x += arrowSize + gap;
        ImageView transmitButton = createTransmitButton(x, centerY, itemSize);

        addContent(lampView, displayView, frequencyLabel, leftArrow, dialView, rightArrow, transmitButton);

        updateFrequencyDisplay();
        startSignalLoop();
    }

    private ImageView createArrow(double x, double centerY, double size, boolean pointsRight) {
        ImageView arrow = Resources.createImageView(Resources.ICON_BACK, size);
        arrow.relocate(x, centerY - arrow.getLayoutBounds().getHeight() / 2);
        arrow.setScaleX(pointsRight ? -1 : 1);
        arrow.setCursor(Cursor.HAND);
        arrow.setOnMouseClicked(event -> {
            if (module.isInteractive()) {
                SoundManager.playBeep(); // penalaan frekuensi bersifat elektronik
            }
            module.changeFrequency(pointsRight ? 1 : -1);
            updateFrequencyDisplay();
        });
        return arrow;
    }

    private ImageView createTransmitButton(double x, double centerY, double size) {
        Image normal = Resources.loadImage(imagePath("mr04_input_button.png"), size * 1.5);
        Image pressed = Resources.loadImage(imagePath("mr04_input_button_pressed.png"), size * 1.5);
        ImageView button = Resources.createImageView(imagePath("mr04_input_button.png"), size);
        button.relocate(x, centerY - size / 2);
        button.setCursor(Cursor.HAND);
        button.setOnMousePressed(event -> {
            if (module.isInteractive()) {
                SoundManager.playPress();
            }
            button.setImage(pressed);
        });
        button.setOnMouseReleased(event -> {
            button.setImage(normal);
            ActionResult result = module.transmit();
            handleResult(result);
            if (module.isSolved()) {
                stopSignalLoop();
            }
        });
        return button;
    }

    private void updateFrequencyDisplay() {
        frequencyLabel.setText(module.getSelectedFrequencyText());
        double middle = (module.getFrequencyCount() - 1) / 2.0;
        dialView.setRotate((module.getSelectedIndex() - middle) * DIAL_DEGREES_PER_STEP);
    }

    /** Mengulang kata dalam Morse tanpa henti: tiap segmen menyalakan atau mematikan lampu. */
    private void startSignalLoop() {
        List<KeyFrame> frames = new ArrayList<>();
        double time = 0;
        for (Signal signal : module.getSignals()) {
            boolean on = signal.on();
            frames.add(new KeyFrame(Duration.millis(time), event -> lampView.setImage(on ? lampOn : lampOff)));
            time += signal.units() * UNIT_MILLIS;
        }
        frames.add(new KeyFrame(Duration.millis(time), event -> lampView.setImage(lampOff)));
        signalTimeline = new Timeline(frames.toArray(new KeyFrame[0]));
        signalTimeline.setCycleCount(Animation.INDEFINITE);
        signalTimeline.play();
    }

    private void stopSignalLoop() {
        if (signalTimeline != null) {
            signalTimeline.stop();
            signalTimeline = null;
        }
        lampView.setImage(lampOff);
    }

    @Override
    public void dispose() {
        stopSignalLoop();
        super.dispose();
    }
}
