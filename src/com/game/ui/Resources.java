package com.game.ui;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Pintu tunggal untuk memuat aset dari classpath. Semua path ditulis di sini,
 * sehingga perubahan nama file cukup diperbaiki di satu tempat.
 * Gambar disimpan di cache agar file yang sama tidak didecode berulang kali.
 */
public final class Resources {

    private static final String IMAGE_DIR = "/com/game/image/";
    private static final String CSS_DIR = "/com/game/css/";

    /** Gambar dimuat sedikit lebih besar dari ukuran tampil agar tetap tajam saat window diperbesar. */
    private static final double SHARPNESS_HEADROOM = 1.5;

    // Gambar umum
    public static final String MAIN_MENU_BACKGROUND = IMAGE_DIR + "backgrounds/main_menu_background.png";
    public static final String LOGO = IMAGE_DIR + "logo/TALK AND DEFUSE.png";

    /**
     * Background Main Bomb Panel terbaru, dari {@code src/com/game/image/backgrounds/b01_main_bomb_panel.png}.
     * Versi lama yang sebelumnya dimuat langsung dari root {@code image/} (tanpa baterai terlihat)
     * tidak lagi dipakai di sini sesuai permintaan pembaruan aset.
     */
    public static final String BOMB_PANEL_BACKGROUND = IMAGE_DIR + "backgrounds/b01_main_bomb_panel.png";
    public static final String RESULT_SUCCESS_BACKGROUND = IMAGE_DIR + "backgrounds/result_success_background.png";
    public static final String RESULT_FAILED_BACKGROUND = IMAGE_DIR + "backgrounds/result_failed_background.png";

    /**
     * Baterai pada panel info bom, dari {@code src/com/game/image/icons/}. Keduanya PNG vertikal
     * (terminal positif di atas) dan dipakai apa adanya oleh {@code BombInfoView}.
     */
    public static final String BATTERY_AA = IMAGE_DIR + "icons/u11_bat_aa.png";
    public static final String BATTERY_D = IMAGE_DIR + "icons/u11_bat_d.png";

    public static final String MODULE_DIR = IMAGE_DIR + "modules/";
    public static final String ICON_CROSS = IMAGE_DIR + "icons/u05_cross.png";
    public static final String ICON_BACK = IMAGE_DIR + "icons/u01_back.png";
    public static final String LED_GREEN_ON = MODULE_DIR + "button/bt07_led_green_active.png";
    public static final String LED_YELLOW_ON = MODULE_DIR + "button/bt07_led_yellow_active.png";
    public static final String LED_OFF = MODULE_DIR + "button/bt07_led_inactive.png";

    /**
     * Konektor kabel, dari {@code src/com/game/image/modules/wire/w08_connector.png}.
     * Catatan lokasi: folder ini "wire" (tunggal), berbeda dari folder aset kabel yang sudah ada
     * di {@code modules/wires/} (jamak) seperti dipakai {@code WireModuleView#imagePath}. Path ini
     * sengaja ditulis terpisah dari {@link #MODULE_DIR} agar sesuai lokasi yang diberikan.
     */
    public static final String WIRE_CONNECTOR = IMAGE_DIR + "modules/wires/w08_connector.png";

    /**
     * Tombol START pada Main Menu, dari {@code src/com/game/image/icons/}.
     * PERLU DIVERIFIKASI: ekstensi file belum diketahui karena file asli tidak disertakan dalam ZIP.
     * Nilai di bawah mengasumsikan {@code .png}, mengikuti konvensi seluruh aset lain pada proyek ini
     * (semua terdaftar sebagai .png di {@code Resources.java} dan di {@code pom.xml} resource filter).
     * Jika file asli berekstensi lain (mis. .jpg), ganti kedua baris ini saja.
     */
    public static final String START_BUTTON_NORMAL = IMAGE_DIR + "icons/u10_start_button_normal.png";
    public static final String START_BUTTON_HOVER = IMAGE_DIR + "icons/u10_start_button_hover.png";

    // Stylesheet
    public static final String GAME_STYLE_CSS = CSS_DIR + "game-style.css";
    public static final String MAIN_MENU_CSS = CSS_DIR + "main-menu.css";
    public static final String BOMB_PANEL_CSS = CSS_DIR + "bomb-panel.css";
    public static final String RESULT_CSS = CSS_DIR + "result.css";
    public static final String HISTORY_CSS = CSS_DIR + "history.css";

    private static final Map<String, Image> IMAGE_CACHE = new HashMap<>();

    private Resources() {
    }

    /** Memuat gambar pada ukuran aslinya. */
    public static Image loadImage(String path) {
        Image cached = IMAGE_CACHE.get(path);
        if (cached != null) {
            return cached;
        }
        URL url = findResource(path);
        return store(path, new Image(url.toExternalForm()), path);
    }

    /**
     * Memuat gambar yang didecode langsung pada lebar tertentu (rasio dijaga).
     * Jauh lebih hemat memori untuk aset 1254x1254 yang ditampilkan kecil.
     */
    public static Image loadImage(String path, double requestedWidth) {
        int width = (int) Math.ceil(requestedWidth);
        String key = path + "@" + width;
        Image cached = IMAGE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        URL url = findResource(path);
        return store(key, new Image(url.toExternalForm(), width, 0, true, true), path);
    }

    private static Image store(String key, Image image, String path) {
        if (image.isError()) {
            throw new ResourceNotFoundException(path, image.getException());
        }
        IMAGE_CACHE.put(key, image);
        return image;
    }

    private static URL findResource(String path) {
        URL url = Resources.class.getResource(path);
        if (url == null) {
            throw new ResourceNotFoundException(path);
        }
        return url;
    }

    /** Mengembalikan URL stylesheet dalam bentuk yang diterima JavaFX. */
    public static String loadStylesheet(String path) {
        return findResource(path).toExternalForm();
    }

    // ---------- ImageView siap pakai ----------

    /** ImageView dengan lebar tampil tertentu; tinggi mengikuti rasio asli. */
    public static ImageView createImageView(String path, double displayWidth) {
        return configure(new ImageView(loadImage(path, displayWidth * SHARPNESS_HEADROOM)), displayWidth);
    }

    /**
     * ImageView dengan ukuran tampil = ukuran asli gambar dikali {@code scale} (rasio dijaga).
     * Memakai skala yang sama untuk beberapa gambar menjaga perbandingan ukuran aslinya.
     */
    public static ImageView createImageViewScaled(String path, double scale) {
        Image nativeImage = loadImage(path);
        return createImageView(path, nativeImage.getWidth() * scale);
    }

    /**
     * Memuat gambar yang akan dipotong lewat {@link #createCroppedView}. Lebar pemuatan dihitung dari
     * skala tampil agar sebagian kecil gambar yang dipotong tetap tajam.
     */
    public static Image loadCroppedImage(String path, double nativeWidth, Rectangle2D region, double displayWidth) {
        double scale = displayWidth / region.getWidth();
        return loadImage(path, Math.min(nativeWidth, nativeWidth * scale * SHARPNESS_HEADROOM));
    }

    /**
     * ImageView yang hanya menampilkan sebagian gambar. {@code region} dinyatakan dalam piksel ukuran asli
     * gambar; konversi ke ukuran gambar yang benar-benar dimuat dilakukan di sini.
     */
    public static ImageView createCroppedView(Image image, double nativeWidth, Rectangle2D region, double displayWidth) {
        double loadedScale = image.getWidth() / nativeWidth;
        ImageView view = new ImageView(image);
        view.setViewport(new Rectangle2D(region.getMinX() * loadedScale, region.getMinY() * loadedScale,
                region.getWidth() * loadedScale, region.getHeight() * loadedScale));
        return configure(view, displayWidth);
    }

    private static ImageView configure(ImageView view, double displayWidth) {
        view.setFitWidth(displayWidth);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }
}