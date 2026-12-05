package com.game.ui.modules;

import com.game.core.SoundManager;
import com.game.modules.ActionResult;
import com.game.modules.MemoryModule;
import com.game.ui.Resources;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;

import java.util.ArrayList;
import java.util.List;

/**
 * Tampilan modul Memory: layar angka di atas, empat tombol berlabel di bawah, dan lima lampu
 * kecil di header yang menyala sesuai tahap yang sudah diselesaikan.
 */
public class MemoryModuleView extends ModuleView {
    private static final double DISPLAY_NATIVE_WIDTH = 1774;
    private static final Rectangle2D DISPLAY_REGION = new Rectangle2D(80, 109, 1616, 672);
    private static final double BUTTON_GAP = 8;

    private final MemoryModule module;
    private final List<ImageView> stageLeds;
    private final Label displayLabel = new Label();
    private final List<Label> buttonLabels = new ArrayList<>();

    public MemoryModuleView(MemoryModule module, Rectangle2D slot) {
        super(module, slot);
        this.module = module;
        this.stageLeds = createStageLeds(MemoryModule.STAGE_COUNT);

        Rectangle2D area = contentArea();
        double aspect = DISPLAY_REGION.getWidth() / DISPLAY_REGION.getHeight();
        double displayWidth = Math.min(area.getWidth() * 0.6, area.getHeight() * 0.42 * aspect);
        double displayHeight = displayWidth / aspect;

        Rectangle2D displayBounds = new Rectangle2D(
                area.getMinX() + (area.getWidth() - displayWidth) / 2, area.getMinY(), displayWidth, displayHeight);
        addDisplay(displayBounds);

        double buttonSize = Math.min((area.getWidth() - 3 * BUTTON_GAP) / 4, area.getHeight() - displayHeight - 12);
        double rowWidth = 4 * buttonSize + 3 * BUTTON_GAP;
        double rowX = area.getMinX() + (area.getWidth() - rowWidth) / 2;
        double spaceBelow = area.getMaxY() - (area.getMinY() + displayHeight);
        double rowY = area.getMinY() + displayHeight + (spaceBelow - buttonSize) / 2;

        for (int position = 1; position <= MemoryModule.BUTTON_COUNT; position++) {
            addButton(position, rowX + (position - 1) * (buttonSize + BUTTON_GAP), rowY, buttonSize);
        }
        refresh();
    }

    private void addDisplay(Rectangle2D bounds) {
        ImageView displayView = Resources.createCroppedView(
                Resources.loadCroppedImage(imagePath("me02_display_blank.png"),
                        DISPLAY_NATIVE_WIDTH, DISPLAY_REGION, bounds.getWidth()),
                DISPLAY_NATIVE_WIDTH, DISPLAY_REGION, bounds.getWidth());
        displayView.relocate(bounds.getMinX(), bounds.getMinY());
        displayView.setMouseTransparent(true);

        displayLabel.getStyleClass().add("memory-display-number");
        displayLabel.setAlignment(Pos.CENTER);
        displayLabel.setPrefSize(bounds.getWidth(), bounds.getHeight());
        displayLabel.relocate(bounds.getMinX(), bounds.getMinY());
        displayLabel.setMouseTransparent(true);

        addContent(displayView, displayLabel);
    }

    private void addButton(int position, double x, double y, double size) {
        ImageView tile = Resources.createImageView(imagePath("me03_number_button.png"), size);
        tile.relocate(x, y);
        tile.setMouseTransparent(true);

        Label label = new Label();
        label.getStyleClass().add("memory-button-label");
        label.setAlignment(Pos.CENTER);
        label.setPrefSize(size, size);
        label.relocate(x, y);
        label.setMouseTransparent(true);
        buttonLabels.add(label);

        Region hitArea = new Region();
        hitArea.getStyleClass().add("memory-hit-area");
        hitArea.setCursor(Cursor.HAND);
        hitArea.relocate(x + size * 0.06, y + size * 0.06);
        hitArea.setPrefSize(size * 0.88, size * 0.88);
        hitArea.setOnMouseClicked(event -> pressButton(position));

        addContent(tile, label, hitArea);
    }

    private void pressButton(int position) {
        ActionResult result = module.pressButton(position);
        if (result != ActionResult.IGNORED) {
            // Tekanan benar -> press. Salah/selesai diputar oleh BombPanelView (strike/solved) tanpa press.
            if (result == ActionResult.PROGRESS) {
                SoundManager.playPress();
            }
            refresh();
            handleResult(result);
        }
    }

    /** Menyalin kondisi model (angka layar, label tombol, tahap) ke tampilan. */
    private void refresh() {
        displayLabel.setText(String.valueOf(module.getDisplayNumber()));
        for (int i = 0; i < buttonLabels.size(); i++) {
            buttonLabels.get(i).setText(String.valueOf(module.getButtonLabel(i + 1)));
        }
        int completedStages = module.isSolved() ? MemoryModule.STAGE_COUNT : module.getStage() - 1;
        updateStageLeds(stageLeds, completedStages);
    }
}
