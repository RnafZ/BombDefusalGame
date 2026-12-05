package com.game.ui.modules;

import com.game.modules.ActionResult;
import com.game.modules.GameModule;
import com.game.ui.Resources;
import javafx.animation.FadeTransition;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Dasar tampilan semua modul. Menempatkan dirinya pada slot panel, menampilkan lampu hijau
 * "solved" di sudut kanan atas (sesuai manual), dan memberi kilatan merah saat terjadi strike.
 * Subclass hanya menyusun isi modul pada {@link #contentArea()} dan memanggil
 * {@link #handleResult(ActionResult)} setelah setiap aksi pemain.
 */
public abstract class ModuleView extends Pane {
    protected static final double PADDING = 12;
    protected static final double HEADER_HEIGHT = 40;
    private static final double SOLVED_LED_SIZE = 32;
    private static final double STAGE_LED_SIZE = 20;

    private final GameModule module;
    private final double width;
    private final double height;
    private final ImageView solvedLed;
    private final Region strikeFlash = new Region();
    private final FadeTransition strikeFade = new FadeTransition(Duration.millis(500), strikeFlash);
    private int contentCount;

    protected ModuleView(GameModule module, Rectangle2D slot) {
        this.module = module;
        this.width = slot.getWidth();
        this.height = slot.getHeight();

        getStyleClass().add("module-view");
        setPrefSize(width, height);
        setMinSize(width, height);
        setMaxSize(width, height);
        relocate(slot.getMinX(), slot.getMinY());

        solvedLed = Resources.createImageView(Resources.LED_OFF, SOLVED_LED_SIZE);
        solvedLed.relocate(width - SOLVED_LED_SIZE - 10, 6);
        solvedLed.setMouseTransparent(true);

        strikeFlash.getStyleClass().add("strike-flash");
        strikeFlash.relocate(5, 5);
        strikeFlash.setPrefSize(width - 10, height - 10);
        strikeFlash.setOpacity(0);
        strikeFlash.setMouseTransparent(true);
        strikeFade.setFromValue(0.55);
        strikeFade.setToValue(0);

        getChildren().addAll(solvedLed, strikeFlash);
        module.setOnStrikeCallback(this::playStrikeFlash);
    }

    /** Area di bawah header tempat isi modul disusun. */
    protected Rectangle2D contentArea() {
        return new Rectangle2D(PADDING, HEADER_HEIGHT, width - 2 * PADDING, height - HEADER_HEIGHT - PADDING);
    }

    /** Menambahkan isi modul di bawah lampu solved dan kilatan strike agar keduanya selalu terlihat. */
    protected void addContent(Node... nodes) {
        getChildren().addAll(contentCount, Arrays.asList(nodes));
        contentCount += nodes.length;
    }

    /** Dipanggil setelah aksi pemain: memperbarui lampu solved bila perlu. */
    protected void handleResult(ActionResult result) {
        if (result != ActionResult.IGNORED && module.isSolved()) {
            solvedLed.setImage(Resources.loadImage(Resources.LED_GREEN_ON, SOLVED_LED_SIZE * 1.5));
        }
    }

    /** Membuat deretan lampu kecil di sisi kiri header untuk menunjukkan tahap yang sudah lewat. */
    protected List<ImageView> createStageLeds(int count) {
        List<ImageView> leds = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            ImageView led = Resources.createImageView(Resources.LED_OFF, STAGE_LED_SIZE);
            led.relocate(PADDING + i * (STAGE_LED_SIZE + 6), 10);
            led.setMouseTransparent(true);
            leds.add(led);
        }
        addContent(leds.toArray(new Node[0]));
        return leds;
    }

    protected void updateStageLeds(List<ImageView> leds, int litCount) {
        Image on = Resources.loadImage(Resources.LED_GREEN_ON, STAGE_LED_SIZE * 1.5);
        Image off = Resources.loadImage(Resources.LED_OFF, STAGE_LED_SIZE * 1.5);
        for (int i = 0; i < leds.size(); i++) {
            leds.get(i).setImage(i < litCount ? on : off);
        }
    }

    /** Path gambar di folder modul ini, misalnya modules/wires/w02_wire_red.png. */
    protected String imagePath(String fileName) {
        return Resources.MODULE_DIR + module.getType().getId() + "/" + fileName;
    }

    private void playStrikeFlash() {
        strikeFade.stop();
        strikeFade.playFromStart();
    }

    /** Menghentikan animasi. Subclass yang punya timeline wajib memanggil super.dispose(). */
    public void dispose() {
        strikeFade.stop();
        strikeFlash.setOpacity(0);
    }
}
