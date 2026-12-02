package com.game.ui;

import javafx.scene.image.Image;

import java.net.URL;

public final class Resources {

    private static final String IMAGE_DIR = "/com/game/image/";
    private static final String CSS_DIR = "/com/game/css/";

    // gambar
    public static final String MAIN_MENU_BACKGROUND = IMAGE_DIR + "backgrounds/main_menu_background.png";
    public static final String LOGO = IMAGE_DIR + "logo/TALK AND DEFUSE.png";
    public static final String BOMB_PANEL_BACKGROUND = IMAGE_DIR + "backgrounds/b01_main_bomb_panel.png";

    // stylesheet
    public static final String GAME_STYLE_CSS = CSS_DIR + "game-style.css";
    public static final String MAIN_MENU_CSS = CSS_DIR + "main-menu.css";
    public static final String BOMB_PANEL_CSS = CSS_DIR + "bomb-panel.css";

    private Resources() {
    }

    // memuat gambar secara langsung (bukan background loading) dan memastikan tidak error
    public static Image loadImage(String path) {
        URL url = Resources.class.getResource(path);
        if (url == null) {
            throw new ResourceNotFoundException(path);
        }
        Image image = new Image(url.toExternalForm());
        if (image.isError()) {
            throw new ResourceNotFoundException(path, image.getException());
        }
        return image;
    }

    // mengembalikan URL stylesheet dalam bentuk yang diterima JavaFX
    public static String loadStylesheet(String path) {
        URL url = Resources.class.getResource(path);
        if (url == null) {
            throw new ResourceNotFoundException(path);
        }
        return url.toExternalForm();
    }
}