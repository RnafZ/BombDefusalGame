package com.game.core;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.function.IntConsumer;

/**
 * Countdown permainan. Memakai satu {@link Timeline} JavaFX sehingga semua callback
 * otomatis berjalan di JavaFX Application Thread dan tidak mungkin ada dua countdown sekaligus.
 *
 * Kecepatan hitung mundur ditentukan jumlah strike:
 * 0 strike = 1000 ms, 1 strike = 800 ms, 2 strike = 667 ms per detik permainan.
 */
public class TimeController {
    private static final long[] TICK_INTERVAL_MILLIS = {1000L, 800L, 667L};

    private final int initialSeconds;
    private int remainingSeconds;
    private int strikeCount;
    private boolean running;
    private Timeline timeline;

    private IntConsumer onTickCallback;
    private Runnable onTimeUpCallback;

    public TimeController(int initialSeconds) {
        this.initialSeconds = initialSeconds;
        this.remainingSeconds = initialSeconds;
    }

    /** Memulai countdown. Dipanggil kedua kali tidak berefek. */
    public void start() {
        if (running || remainingSeconds <= 0) {
            return;
        }
        running = true;
        restartTimeline();
    }

    public void stop() {
        running = false;
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
    }

    /** Memperbarui kecepatan sesuai strike. Timeline lama dihentikan sebelum yang baru dibuat. */
    public void setStrikeCount(int strikes) {
        this.strikeCount = strikes;
        if (running) {
            restartTimeline();
        }
    }

    private void restartTimeline() {
        if (timeline != null) {
            timeline.stop();
        }
        timeline = new Timeline(new KeyFrame(Duration.millis(getTickIntervalMillis()), event -> tick()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    private long getTickIntervalMillis() {
        return TICK_INTERVAL_MILLIS[Math.min(strikeCount, TICK_INTERVAL_MILLIS.length - 1)];
    }

    /** Satu detik permainan berlalu. */
    private void tick() {
        if (!running) {
            return;
        }
        remainingSeconds--;
        if (onTickCallback != null) {
            onTickCallback.accept(remainingSeconds);
        }
        // Callback tick bisa saja menghentikan game; jangan lanjut jika begitu.
        if (running && remainingSeconds <= 0) {
            stop();
            if (onTimeUpCallback != null) {
                onTimeUpCallback.run();
            }
        }
    }

    /** Mengubah detik menjadi teks "mm:ss", misalnya 420 menjadi "07:00". */
    public static String formatTime(int totalSeconds) {
        int safeSeconds = Math.max(0, totalSeconds);
        return String.format("%02d:%02d", safeSeconds / 60, safeSeconds % 60);
    }

    public void setOnTickCallback(IntConsumer callback) { this.onTickCallback = callback; }
    public void setOnTimeUpCallback(Runnable callback) { this.onTimeUpCallback = callback; }
    public int getRemainingSeconds() { return remainingSeconds; }
    public int getInitialSeconds() { return initialSeconds; }
    public boolean isRunning() { return running; }
}
