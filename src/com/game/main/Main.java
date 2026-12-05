package com.game.main;

import com.game.ui.ErrorDialog;
import com.game.ui.GameFrame;
import com.game.ui.ResourceNotFoundException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/** Titik masuk aplikasi: membuat GameFrame lalu menampilkan Main Menu. */
public class Main extends Application {
    private GameFrame gameFrame;

    @Override
    public void start(Stage primaryStage) {
        try {
            gameFrame = new GameFrame(primaryStage);
            gameFrame.show();
        } catch (ResourceNotFoundException e) {
            ErrorDialog.show("Aset game tidak lengkap. Periksa folder image dan css.", e);
            Platform.exit();
        }
    }

    @Override
    public void stop() {
        if (gameFrame != null) {
            gameFrame.shutdown();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}