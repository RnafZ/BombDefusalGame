package com.game.ui;

import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainMenuView extends StackPane {
    private static final double DESIGN_WIDTH = 1280;
    private static final double DESIGN_HEIGHT = 720;
    private static final double LOGO_WIDTH = 640;

    // koordinat ini diambil dari Photoshop: Rectangular Marquee Tool menampilkan posisi dan ukuran area yang dipilih
    private static final Rectangle2D LOGO_VISIBLE_AREA = new Rectangle2D(110, 360, 1316, 228);

    private final ImageView backgroundView;
    private final Image backgroundImage;

    public MainMenuView(Runnable onStart) {
        getStyleClass().add("menu-root");
        getStylesheets().add(Resources.loadStylesheet(Resources.MAIN_MENU_CSS));

        backgroundImage = Resources.loadImage(Resources.MAIN_MENU_BACKGROUND);
        backgroundView = new ImageView(backgroundImage);
        backgroundView.setPreserveRatio(true);
        backgroundView.setSmooth(true);
        backgroundView.setManaged(false);      // ukurannya diatur manual agar menutupi seluruh window
        backgroundView.setMouseTransparent(true);

        widthProperty().addListener((observable, oldValue, newValue) -> fitBackground());
        heightProperty().addListener((observable, oldValue, newValue) -> fitBackground());

        getChildren().addAll(backgroundView,
                new ScaledCanvas(DESIGN_WIDTH, DESIGN_HEIGHT, createForeground(onStart)));
    }

    // move backgroundView ke tengah window dan ubah ukurannya agar menutupi seluruh window 
    private void fitBackground() {
        double width = getWidth();
        double height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        double scale = Math.max(width / backgroundImage.getWidth(), height / backgroundImage.getHeight());
        double fittedWidth = backgroundImage.getWidth() * scale;
        double fittedHeight = backgroundImage.getHeight() * scale;
        backgroundView.setFitWidth(fittedWidth);
        backgroundView.setLayoutX((width - fittedWidth) / 2);
        backgroundView.setLayoutY((height - fittedHeight) / 2);
    }

    private StackPane createForeground(Runnable onStart) {
        ImageView logo = new ImageView(Resources.loadImage(Resources.LOGO));
        logo.setViewport(LOGO_VISIBLE_AREA);
        logo.setFitWidth(LOGO_WIDTH);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);

        Label tagline = new Label("YOUR PARTNER'S LIFE IS IN YOUR WORDS");
        tagline.getStyleClass().add("menu-tagline");

        Button startButton = new Button("START");
        startButton.getStyleClass().add("menu-start-button");
        startButton.setPrefSize(320, 76);
        startButton.setDefaultButton(true);
        startButton.setOnAction(event -> onStart.run());

        VBox column = new VBox(26, logo, tagline, startButton);
        column.setAlignment(Pos.CENTER);
        column.setTranslateY(40);

        StackPane foreground = new StackPane(column);
        foreground.setAlignment(Pos.CENTER);
        return foreground;
    }
}