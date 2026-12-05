package com.game.ui;

import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Halaman awal: background, logo, tagline, tombol START, dan tombol HISTORY.
 * View ini tidak mengenal logika permainan; ia hanya memanggil callback yang diberikan.
 */
public class MainMenuView extends StackPane {
    private static final double DESIGN_WIDTH = 1280;
    private static final double DESIGN_HEIGHT = 720;
    private static final double LOGO_WIDTH = 640;

    /** Lebar tampil tombol START berbasis gambar; sama dengan lebar tombol JavaFX lama (prefSize 320x76). */
    private static final double START_BUTTON_WIDTH = 320;

    /**
     * Area logo yang benar-benar terlihat pada "TALK AND DEFUSE.png". File aslinya 1536x1024
     * dengan margin transparan besar, sehingga tanpa dipotong logo tampak kecil dan tidak rata tengah.
     */
    private static final Rectangle2D LOGO_VISIBLE_AREA = new Rectangle2D(110, 360, 1316, 228);

    public MainMenuView(Runnable onStart, Runnable onHistory) {
        getStyleClass().add("menu-root");
        getStylesheets().add(Resources.loadStylesheet(Resources.MAIN_MENU_CSS));

        getChildren().addAll(
                new CoverImageView(Resources.loadImage(Resources.MAIN_MENU_BACKGROUND)),
                new ScaledCanvas(DESIGN_WIDTH, DESIGN_HEIGHT, createForeground(onStart, onHistory)));
    }

    private StackPane createForeground(Runnable onStart, Runnable onHistory) {
        ImageView logo = new ImageView(Resources.loadImage(Resources.LOGO));
        logo.setViewport(LOGO_VISIBLE_AREA);
        logo.setFitWidth(LOGO_WIDTH);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);

        Label tagline = new Label("YOUR PARTNER'S LIFE IS IN YOUR WORDS");
        tagline.getStyleClass().add("menu-tagline");

        Button startButton = createStartButton(onStart);

        Button historyButton = new Button("HISTORY");
        historyButton.getStyleClass().add("secondary-button");
        historyButton.setPrefSize(320, 56);
        historyButton.setOnAction(event -> onHistory.run());

        VBox column = new VBox(22, logo, tagline, startButton, historyButton);
        column.setAlignment(Pos.CENTER);
        column.setTranslateY(30);

        StackPane foreground = new StackPane(column);
        foreground.setAlignment(Pos.CENTER);
        return foreground;
    }

    /**
     * Tombol START berbasis gambar (u10_start_button_normal / u10_start_button_hover).
     * <p>
     * Sebelumnya tombol ini adalah {@link ImageView} polos dengan {@code setOnMouseClicked} /
     * {@code setOnMouseEntered} / {@code setOnMouseExited} manual. Itu penyebab utama keluhan
     * "kurang responsif" dan "tidak bisa dipakai dengan keyboard": {@link ImageView} bukan
     * {@code Control}, jadi ia tidak punya status armed/disarmed bawaan, tidak bisa menerima fokus,
     * dan tidak merespons Enter/Space sama sekali — satu-satunya jalur aktivasi adalah event mouse
     * mentah, yang terasa kurang stabil dibanding mekanisme klik {@link Button} yang sudah teruji.
     * <p>
     * Di sini tombol dibuat sebagai {@link Button} sungguhan dengan gambar sebagai {@code graphic}:
     * <ul>
     *   <li>Aktivasi memakai {@code setOnAction}, yang otomatis berlaku untuk klik mouse, tombol
     *       Enter (lewat {@code setDefaultButton}) dan tombol Space saat tombol sedang fokus —
     *       dan hanya terpicu sekali per aktivasi, sesuai perilaku bawaan {@link Button}.</li>
     *   <li>Background, border, padding, dan radius bawaan {@link Button} dihapus lewat CSS
     *       (lihat kelas {@code start-image-button} pada main-menu.css) sehingga yang terlihat
     *       murni gambar asli, bukan desain baru.</li>
     *   <li>Pergantian normal/hover hanya mengganti {@code Image} pada satu {@link ImageView} yang
     *       sama (ukurannya tetap, fitWidth/fitHeight tidak berubah), sehingga tidak ada pergeseran
     *       layout atau posisi saat kursor masuk/keluar.</li>
     *   <li>Tidak ada animasi scale, bounce, atau glow tambahan; satu-satunya efek "pressed" adalah
     *       opacity sedikit lebih rendah lewat CSS (lihat {@code start-image-button:pressed}).</li>
     * </ul>
     * Catatan area klik: gambar berukuran asli 2172x724 piksel dengan margin transparan di sekitar
     * glyph tombol. Area klik {@link Button} di sini masih mengikuti kotak pembatas (bounding box)
     * graphic-nya, sama seperti {@link ImageView} biasa — JavaFX tidak melakukan hit-test berbasis
     * alpha secara bawaan. Ini PERLU DIVERIFIKASI secara visual terhadap aset asli: jika margin
     * transparannya besar, area klik akan terasa lebih luas dari glyph yang terlihat. Memperbaikinya
     * dengan tepat memerlukan koordinat area buram/non-transparan sebenarnya dari file asli, yang
     * belum bisa saya ukur di lingkungan ini.
     */
    private Button createStartButton(Runnable onStart) {
        Image normalImage = Resources.loadImage(Resources.START_BUTTON_NORMAL, START_BUTTON_WIDTH * 1.5);
        Image hoverImage = Resources.loadImage(Resources.START_BUTTON_HOVER, START_BUTTON_WIDTH * 1.5);

        ImageView graphic = Resources.createImageView(Resources.START_BUTTON_NORMAL, START_BUTTON_WIDTH);
        graphic.setMouseTransparent(true);

        Button button = new Button();
        button.getStyleClass().add("start-image-button");
        button.setGraphic(graphic);
        button.setDefaultButton(true);
        button.setFocusTraversable(true);
        button.setOnAction(event -> onStart.run());
        button.hoverProperty().addListener((observable, wasHovering, isHovering) ->
                graphic.setImage(isHovering ? hoverImage : normalImage));

        return button;
    }
}
