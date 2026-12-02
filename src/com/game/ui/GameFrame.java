package com.game.ui;

import com.game.core.GameController;
import com.game.core.GameSession;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

public class GameFrame {
    private static final String TITLE = "TALK AND DEFUSE";
    private static final double WINDOW_WIDTH = 1280;
    private static final double WINDOW_HEIGHT = 720;
    private static final double MIN_WIDTH = 960;
    private static final double MIN_HEIGHT = 540;

    private final Stage stage;
    private final Scene scene;
    private final GameController gameController = new GameController();
    private final MainMenuView mainMenuView;
    private BombPanelView bombPanelView;

    public GameFrame(Stage stage) {
        this.stage = stage;
        this.mainMenuView = new MainMenuView(this::startNewGame);

        this.scene = new Scene(mainMenuView, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(Resources.loadStylesheet(Resources.GAME_STYLE_CSS));
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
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
    }

    // START ditekan membuat sesi baru lalu menampilkan panel bom pada Stage yang sama
    // jika gagal memuat aset, menampilkan dialog kesalahan dan kembali ke Main Menu
    private void startNewGame() {
        disposeBombPanel();
        try {
            gameController.startGame();
            bombPanelView = new BombPanelView(gameController);
            scene.setRoot(bombPanelView);
        } catch (ResourceNotFoundException e) {
            // Jika aset gagal dimuat, hentikan sesi agar timer tidak berjalan tanpa tampilan.
            gameController.stopCurrentGame();
            ErrorDialog.show("Panel bom tidak dapat ditampilkan.", e);
            showMainMenu();
        }
    }

    private void showMainMenu() {
        disposeBombPanel();
        scene.setRoot(mainMenuView);
    }

    // dipanggil sekali ketika permainan menang atau kalah
    // sementara kembali ke Main Menu; akan diganti Result Screen pada tahap E
    private void handleGameEnded(GameSession session) {
        showMainMenu();
    }

    private void disposeBombPanel() {
        if (bombPanelView != null) {
            bombPanelView.dispose();
            bombPanelView = null;
        }
    }

    /** Dipanggil saat aplikasi ditutup agar timer tidak tertinggal. */
    public void shutdown() {
        gameController.stopCurrentGame();
    }
}