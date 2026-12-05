package com.game.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/** Dialog sederhana untuk menampilkan kesalahan yang tidak bisa dipulihkan. */
public final class ErrorDialog {

    private ErrorDialog() {
    }

    public static void show(String message, Throwable error) {
        String detail = error == null ? "" : "\n\n" + error.getMessage();
        Alert alert = new Alert(Alert.AlertType.ERROR, message + detail, ButtonType.OK);
        alert.setTitle("TALK AND DEFUSE");
        alert.setHeaderText("Terjadi kesalahan");
        alert.showAndWait();
    }
}
