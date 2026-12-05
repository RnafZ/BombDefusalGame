package com.game.ui;

import com.game.core.GameController;
import com.game.core.GameSession;
import com.game.core.SoundManager;
import com.game.storage.GameHistoryRepository;
import com.game.storage.GameRecord;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

/**
 * Jendela utama game. Hanya ada satu Stage dan satu Scene; perpindahan halaman dilakukan
 * dengan mengganti root Scene. Class ini menghubungkan View, GameController, dan penyimpanan
 * riwayat tanpa memuat logika permainan.
 */
public class GameFrame {
    private static final String TITLE = "TALK AND DEFUSE";
    private static final double WINDOW_WIDTH = 1280;
    private static final double WINDOW_HEIGHT = 720;
    private static final double MIN_WIDTH = 960;
    private static final double MIN_HEIGHT = 540;

    /** Jeda agar pemain sempat melihat kondisi terakhir panel sebelum Result Screen muncul. */
    private static final double RESULT_DELAY_MILLIS = 1200;

    private final Stage stage;
    private final Scene scene;
    private final GameController gameController = new GameController();
    private final GameHistoryRepository historyRepository = new GameHistoryRepository();
    private final PauseTransition resultDelay = new PauseTransition(Duration.millis(RESULT_DELAY_MILLIS));
    private final MainMenuView mainMenuView;
    private BombPanelView bombPanelView;

    public GameFrame(Stage stage) {
        this.stage = stage;
        this.mainMenuView = new MainMenuView(this::startNewGame, this::showHistory);

        this.scene = new Scene(mainMenuView, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(Resources.loadStylesheet(Resources.GAME_STYLE_CSS));
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
            }
        });

        // Satu titik untuk suara klik semua Button JavaFX (menu, riwayat, result). Tombol berbasis
        // ImageView di modul bom tidak memicu ActionEvent, sehingga tidak ikut terhitung dua kali.
        scene.addEventFilter(ActionEvent.ACTION, event -> {
            if (event.getTarget() instanceof Button) {
                SoundManager.playPress();
            }
        });

        gameController.setOnGameEndedCallback(this::handleGameEnded);
    }

    public void show() {
        stage.setTitle(TITLE);
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        stage.setFullScreenExitHint("Tekan F11 untuk keluar dari layar penuh");
        stage.setScene(scene);
        stage.show();
        SoundManager.playMenuBGM();
    }

    // ---------- Perpindahan halaman ----------

    /** START atau PLAY AGAIN: membuat sesi baru lalu menampilkan panel bom pada Stage yang sama. */
    private void startNewGame() {
        SoundManager.stopBGM();
        resultDelay.stop();
        disposeBombPanel();
        try {
            gameController.startGame();
            bombPanelView = new BombPanelView(gameController);
            scene.setRoot(bombPanelView);
            // Timer dimulai setelah panel tampil agar waktu tidak terpotong proses pemuatan gambar.
            Platform.runLater(gameController::startTimer);
        } catch (ResourceNotFoundException e) {
            // Jika aset gagal dimuat, hentikan sesi agar timer tidak berjalan tanpa tampilan.
            gameController.stopCurrentGame();
            ErrorDialog.show("Panel bom tidak dapat ditampilkan.", e);
            showMainMenu();
        }
    }

    private void showMainMenu() {
        resultDelay.stop();
        disposeBombPanel();
        scene.setRoot(mainMenuView);
        // Aman dipanggil berulang: SoundManager tidak memulai ulang BGM yang sudah berjalan.
        SoundManager.playMenuBGM();
    }

    private void showHistory() {
        resultDelay.stop();
        disposeBombPanel();
        try {
            scene.setRoot(new HistoryView(historyRepository, this::showMainMenu));
        } catch (ResourceNotFoundException e) {
            ErrorDialog.show("Halaman riwayat tidak dapat ditampilkan.", e);
        }
    }

    // ---------- Akhir permainan ----------

    /**
     * Dipanggil sekali ketika permainan menang atau kalah. Riwayat langsung disimpan, lalu
     * Result Screen ditampilkan setelah jeda singkat.
     */
    private void handleGameEnded(GameSession session) {
        // Satu kali per sesi (GameController menjaganya): defuse untuk menang, explosion untuk kalah
        // (3 strike maupun waktu habis).
        if (session.isWin()) {
            SoundManager.playDefuse();
        } else {
            SoundManager.playExplosion();
        }
        String saveError = saveHistory(session);
        resultDelay.setOnFinished(event -> showResult(session, saveError));
        resultDelay.playFromStart();
    }

    /** Menulis hasil permainan ke file riwayat. Mengembalikan pesan kesalahan, atau null jika berhasil. */
    private String saveHistory(GameSession session) {
        try {
            historyRepository.append(GameRecord.fromSession(session));
            return null;
        } catch (IOException e) {
            System.err.println("[Riwayat] Gagal menyimpan: " + e.getMessage());
            return e.getMessage();
        }
    }

    private void showResult(GameSession session, String saveError) {
        disposeBombPanel();
        try {
            scene.setRoot(new ResultView(session, saveError,
                    this::startNewGame, this::showHistory, this::showMainMenu));
        } catch (ResourceNotFoundException e) {
            ErrorDialog.show("Result Screen tidak dapat ditampilkan.", e);
            showMainMenu();
        }
    }

    private void disposeBombPanel() {
        if (bombPanelView != null) {
            bombPanelView.dispose();
            bombPanelView = null;
        }
    }

    /** Dipanggil saat aplikasi ditutup agar timer tidak tertinggal. */
    public void shutdown() {
        resultDelay.stop();
        gameController.stopCurrentGame();
        SoundManager.stopBGM();
    }
}
