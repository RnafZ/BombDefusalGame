package com.game.ui;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;

/**
 * Gambar latar mode "cover": diperbesar sampai menutupi seluruh area tanpa mengubah rasio,
 * kelebihannya terpotong di tepi. Dipakai oleh Main Menu, Result Screen, dan halaman Riwayat.
 */
public class CoverImageView extends Region {
    private final Image image;
    private final ImageView imageView = new ImageView();
    private final Rectangle clip = new Rectangle();

    public CoverImageView(Image image) {
        this.image = image;
        imageView.setImage(image);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setManaged(false);      // posisi dan ukuran diatur manual di layoutChildren
        imageView.setMouseTransparent(true);
        getChildren().add(imageView);
        setClip(clip);
    }

    @Override
    protected void layoutChildren() {
        double width = getWidth();
        double height = getHeight();
        clip.setWidth(width);
        clip.setHeight(height);
        if (width <= 0 || height <= 0) {
            return;
        }
        double scale = Math.max(width / image.getWidth(), height / image.getHeight());
        double fittedWidth = image.getWidth() * scale;
        double fittedHeight = image.getHeight() * scale;
        imageView.setFitWidth(fittedWidth);
        imageView.setLayoutX((width - fittedWidth) / 2);
        imageView.setLayoutY((height - fittedHeight) / 2);
    }

    @Override
    protected double computePrefWidth(double height) {
        return 0;
    }

    @Override
    protected double computePrefHeight(double width) {
        return 0;
    }
}
