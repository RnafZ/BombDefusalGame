package com.game.ui.modules;

import com.game.core.SoundManager;
import com.game.modules.ButtonModule;
import com.game.modules.ButtonModule.ButtonColor;
import com.game.modules.ButtonModule.StripColor;
import com.game.modules.ActionResult;
import com.game.ui.Resources;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.EnumMap;
import java.util.Map;

/**
 * Tampilan modul The Button. Tombol bereaksi pada tekan dan lepas (bukan klik), karena aturan
 * modul bergantung pada lamanya tombol ditahan. Lampu strip hanya menyala selama tombol ditekan.
 */
public class ButtonModuleView extends ModuleView {
    private static final double LABEL_HEIGHT = 36;
    private static final double LED_MAX_SIZE = 70;

    private static final Map<ButtonColor, String> NORMAL_FILES = new EnumMap<>(ButtonColor.class);
    private static final Map<ButtonColor, String> PRESSED_FILES = new EnumMap<>(ButtonColor.class);
    private static final Map<StripColor, String> LED_FILES = new EnumMap<>(StripColor.class);

    static {
        NORMAL_FILES.put(ButtonColor.RED, "bt02_button_red.png");
        NORMAL_FILES.put(ButtonColor.BLUE, "bt03_button_blue.png");
        NORMAL_FILES.put(ButtonColor.YELLOW, "bt04_button_yellow.png");
        NORMAL_FILES.put(ButtonColor.WHITE, "bt05_button_white.png");
        PRESSED_FILES.put(ButtonColor.RED, "bt06_button_red_pressed.png");
        PRESSED_FILES.put(ButtonColor.BLUE, "bt06_button_blue_pressed.png");
        PRESSED_FILES.put(ButtonColor.YELLOW, "bt06_button_yellow_pressed.png");
        PRESSED_FILES.put(ButtonColor.WHITE, "bt06_button_white_pressed.png");
        LED_FILES.put(StripColor.BLUE, "bt07_led_blue_active.png");
        LED_FILES.put(StripColor.RED, "bt07_led_red_active.png");
        LED_FILES.put(StripColor.YELLOW, "bt07_led_yellow_active.png");
        LED_FILES.put(StripColor.GREEN, "bt07_led_green_active.png");
    }

    private final ButtonModule module;
    private final ImageView buttonView;
    private final ImageView stripLedView;
    private final Image normalImage;
    private final Image pressedImage;
    private final Image stripLitImage;
    private final Image stripOffImage;
    private boolean pressed;

    public ButtonModuleView(ButtonModule module, Rectangle2D slot) {
        super(module, slot);
        this.module = module;

        Rectangle2D area = contentArea();
        // Gambar tombol punya margin transparan sekitar 13%, jadi ukurannya boleh sedikit melebihi area.
        double size = Math.min(area.getHeight() * 1.15, area.getWidth() * 0.62);
        double buttonX = area.getMinX();
        double buttonY = area.getMinY() + (area.getHeight() - size) / 2;

        normalImage = Resources.loadImage(imagePath(NORMAL_FILES.get(module.getButtonColor())), size * 1.5);
        pressedImage = Resources.loadImage(imagePath(PRESSED_FILES.get(module.getButtonColor())), size * 1.5);
        buttonView = Resources.createImageView(imagePath(NORMAL_FILES.get(module.getButtonColor())), size);
        buttonView.relocate(buttonX, buttonY);
        buttonView.setCursor(Cursor.HAND);
        buttonView.setOnMousePressed(event -> pressButton());
        buttonView.setOnMouseReleased(event -> releaseButton());

        Label label = new Label(module.getLabel().getText());
        label.getStyleClass().addAll("button-label", isLightButton() ? "button-label-dark" : "button-label-light");
        label.setAlignment(Pos.CENTER);
        label.setPrefSize(size * 0.5, LABEL_HEIGHT);
        label.relocate(buttonX + size * 0.25, buttonY + (size - LABEL_HEIGHT) / 2);
        label.setMouseTransparent(true);

        // Lampu strip berada di ruang kosong di sebelah kanan tombol, bagian atas.
        double rightX = buttonX + size + 8;
        double rightWidth = area.getMaxX() - rightX;
        double ledSize = Math.min(rightWidth * 0.75, LED_MAX_SIZE);
        stripLitImage = Resources.loadImage(imagePath(LED_FILES.get(module.getStripColor())), ledSize * 1.5);
        stripOffImage = Resources.loadImage(imagePath("bt07_led_inactive.png"), ledSize * 1.5);
        stripLedView = Resources.createImageView(imagePath("bt07_led_inactive.png"), ledSize);
        stripLedView.relocate(rightX + (rightWidth - ledSize) / 2, area.getMinY() + area.getHeight() * 0.18);
        stripLedView.setMouseTransparent(true);

        addContent(buttonView, label, stripLedView);
    }

    /** Tombol putih dan kuning terang memakai teks gelap agar terbaca. */
    private boolean isLightButton() {
        return module.getButtonColor() == ButtonColor.WHITE || module.getButtonColor() == ButtonColor.YELLOW;
    }

    private void pressButton() {
        if (pressed || !module.isInteractive()) {
            return;
        }
        pressed = true;
        SoundManager.playPress(); // suara saat tombol ditekan; hasil (strike/solved) berbunyi saat dilepas
        module.press();
        buttonView.setImage(pressedImage);
        stripLedView.setImage(stripLitImage);
    }

    private void releaseButton() {
        if (!pressed) {
            return;
        }
        pressed = false;
        buttonView.setImage(normalImage);
        stripLedView.setImage(stripOffImage);
        ActionResult result = module.release();
        handleResult(result);
    }
}
