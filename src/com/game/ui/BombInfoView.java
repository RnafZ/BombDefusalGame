package com.game.ui;

import com.game.core.Bomb;
import com.game.core.GameSession;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Panel informasi bom di kiri bawah: serial number, baterai, indikator, port, tiga lampu strike,
 * dan jumlah modul selesai. Semua datanya dibaca dari objek {@link Bomb}.
 */
public class BombInfoView extends Pane {
    /**
     * Skala tampil baterai terhadap ukuran asli PNG (u11_bat_aa 192x342, u11_bat_d 206x366).
     * Satu skala untuk kedua jenis menjaga perbandingan ukuran aslinya (D sedikit lebih besar dari AA).
     * Pada 0.25, baterai D setinggi sekitar 92 px dan tiga baterai (maksimum pada Bomb) hanya memakai
     * sekitar 160 px dari lebar INFO_BODY (301 px), sehingga tidak menyentuh kotak strike di kanan.
     */
    private static final double BATTERY_SCALE = 0.25;
    private static final double BATTERY_GAP = 8;
    private static final double LED_SIZE = 28;
    private static final double STRIKE_ICON_SIZE = 44;
    private static final double STRIKE_OFF_OPACITY = 0.18;

    private final Bomb bomb;
    private final List<ImageView> strikeIcons = new ArrayList<>();
    private final Label solvedLabel = new Label();

    public BombInfoView(Bomb bomb) {
        this.bomb = bomb;
        getChildren().addAll(createSerialStrip(), createBody());
        createStatusSlots();
        setStrikes(bomb.getStrikes());
        setSolvedCount(bomb.getSolvedModuleCount());
    }

    private HBox createSerialStrip() {
        Label caption = new Label("SERIAL");
        caption.getStyleClass().add("info-caption");
        Label serial = new Label(bomb.getSerialNumber());
        serial.getStyleClass().add("info-serial");

        HBox strip = new HBox(14, caption, serial);
        strip.setAlignment(Pos.CENTER_LEFT);
        strip.setPadding(new Insets(0, 0, 0, 20));
        place(strip, PanelLayout.INFO_STRIP);
        return strip;
    }

    private VBox createBody() {
        VBox body = new VBox(10, createBatteryBlock(), createBatteryText(), createIndicatorRow(), createPortLabel());
        body.setPadding(new Insets(8, 10, 8, 12));
        place(body, PanelLayout.INFO_BODY);
        body.setLayoutY(body.getLayoutY() + 9);
        return body;
    }

    /**
     * Satu ImageView PNG asli per baterai, sesuai jumlah dan jenis pada objek {@link Bomb}:
     * semua AA lebih dulu, lalu D. Tinggi blok tetap (mengikuti baterai D) agar elemen di bawahnya
     * tidak bergeser ketika jumlah baterai berubah.
     */
    private HBox createBatteryBlock() {
        HBox block = new HBox(BATTERY_GAP);
        block.setAlignment(Pos.BOTTOM_LEFT);
        block.setMinHeight(batteryBlockHeight());
        block.setPrefHeight(batteryBlockHeight());
        block.setMaxHeight(batteryBlockHeight());
        if (bomb.getTotalBatteries() == 0) {
            Label none = new Label("NO BATTERY");
            none.getStyleClass().add("info-value");
            block.setAlignment(Pos.CENTER_LEFT);
            block.getChildren().add(none);
            return block;
        }
        addBatteries(block, Resources.BATTERY_AA, bomb.getBatteryAA());
        addBatteries(block, Resources.BATTERY_D, bomb.getBatteryD());
        return block;
    }

    private static void addBatteries(HBox block, String path, int count) {
        for (int i = 0; i < count; i++) {
            ImageView battery = Resources.createImageViewScaled(path, BATTERY_SCALE);
            battery.setMouseTransparent(true);
            block.getChildren().add(battery);
        }
    }

    /** Tinggi PNG baterai terbesar (D) pada skala tampil; dibaca dari gambar, bukan angka tetap. */
    private static double batteryBlockHeight() {
        return Resources.loadImage(Resources.BATTERY_D).getHeight() * BATTERY_SCALE;
    }

    private Label createBatteryText() {
        Label text = new Label(String.format("AA \u00d7%d    D \u00d7%d", bomb.getBatteryAA(), bomb.getBatteryD()));
        text.getStyleClass().add("info-value");
        return text;
    }

    /** Setiap indikator ditampilkan dengan lampu kuning bila menyala dan lampu padam bila tidak. */
    private HBox createIndicatorRow() {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        for (Map.Entry<String, Boolean> indicator : bomb.getIndicators().entrySet()) {
            Label name = new Label(indicator.getKey());
            name.getStyleClass().add("info-value");
            String ledPath = indicator.getValue() ? Resources.LED_YELLOW_ON : Resources.LED_OFF;
            HBox chip = new HBox(4, name, Resources.createImageView(ledPath, LED_SIZE));
            chip.setAlignment(Pos.CENTER_LEFT);
            row.getChildren().add(chip);
        }
        return row;
    }

    private Label createPortLabel() {
        String ports = bomb.getPorts().isEmpty() ? "NONE" : String.join(", ", bomb.getPorts());
        Label label = new Label("PORT: " + ports);
        label.getStyleClass().addAll("info-value", "info-small");
        label.setWrapText(true);
        label.setPrefWidth(PanelLayout.INFO_BODY.getWidth() - 22);
        return label;
    }

    /** Tiga kotak kecil untuk strike dan satu kotak untuk modul selesai. */
    private void createStatusSlots() {
        for (Rectangle2D slot : PanelLayout.INFO_STRIKE_SLOTS) {
            ImageView icon = Resources.createImageView(Resources.ICON_CROSS, STRIKE_ICON_SIZE);
            icon.relocate(slot.getMinX() + (slot.getWidth() - STRIKE_ICON_SIZE) / 2,
                    slot.getMinY() + (slot.getHeight() - icon.getLayoutBounds().getHeight()) / 2);
            strikeIcons.add(icon);
            getChildren().add(icon);
        }
        solvedLabel.getStyleClass().add("info-solved");
        solvedLabel.setAlignment(Pos.CENTER);
        place(solvedLabel, PanelLayout.INFO_SOLVED_SLOT);
        getChildren().add(solvedLabel);
    }

    private static void place(javafx.scene.layout.Region node, Rectangle2D bounds) {
        node.relocate(bounds.getMinX(), bounds.getMinY());
        node.setPrefSize(bounds.getWidth(), bounds.getHeight());
    }

    /** Menyalakan ikon strike sebanyak jumlah strike yang sudah terjadi. */
    public void setStrikes(int strikes) {
        for (int i = 0; i < strikeIcons.size(); i++) {
            strikeIcons.get(i).setOpacity(i < strikes ? 1.0 : STRIKE_OFF_OPACITY);
        }
    }

    public void setSolvedCount(int solved) {
        solvedLabel.setText(solved + "/" + GameSession.MODULE_COUNT);
    }
}