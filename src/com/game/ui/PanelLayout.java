package com.game.ui;

import javafx.geometry.Rectangle2D;

import java.util.List;

/**
 * Koordinat area di dalam gambar "b01_main_bomb_panel.png" (1586x992 piksel).
 * Posisi ini diukur dari area gelap pada gambar asli. Elemen UI ditempatkan secara manual
 * dengan koordinat ini karena panel adalah gambar tetap; ScaledCanvas yang menjaga
 * posisinya tetap tepat saat window berubah ukuran.
 */
public final class PanelLayout {
    public static final double WIDTH = 1586;
    public static final double HEIGHT = 992;

    public static final Rectangle2D TOP_LEFT_SLOT = new Rectangle2D(74, 118, 395, 298);
    public static final Rectangle2D TIMER_SLOT = new Rectangle2D(519, 118, 551, 298);
    public static final Rectangle2D TOP_RIGHT_SLOT = new Rectangle2D(1121, 118, 393, 298);
    public static final Rectangle2D BOTTOM_MIDDLE_SLOT = new Rectangle2D(566, 463, 528, 379);
    public static final Rectangle2D BOTTOM_RIGHT_SLOT = new Rectangle2D(1149, 463, 364, 379);

    public static final Rectangle2D INFO_STRIP = new Rectangle2D(82, 490, 420, 77);
    public static final Rectangle2D INFO_BODY = new Rectangle2D(78, 588, 301, 242);

    /** Tiga kotak kecil di sisi kanan panel info, dipakai sebagai indikator strike 1 sampai 3. */
    public static final List<Rectangle2D> INFO_STRIKE_SLOTS = List.of(
            new Rectangle2D(396, 588, 111, 54),
            new Rectangle2D(396, 651, 111, 54),
            new Rectangle2D(396, 714, 111, 54));

    /** Kotak kecil keempat: jumlah modul yang sudah selesai. */
    public static final Rectangle2D INFO_SOLVED_SLOT = new Rectangle2D(395, 777, 112, 53);

    /** Urutan slot modul: kiri-atas, kanan-atas, tengah-bawah, kanan-bawah (slot tengah-atas milik timer). */
    public static final List<Rectangle2D> MODULE_SLOTS =
            List.of(TOP_LEFT_SLOT, TOP_RIGHT_SLOT, BOTTOM_MIDDLE_SLOT, BOTTOM_RIGHT_SLOT);

    private PanelLayout() {
    }
}
