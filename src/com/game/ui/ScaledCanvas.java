package com.game.ui;

import javafx.scene.layout.Region;

public class ScaledCanvas extends Region {
    private final double designWidth;
    private final double designHeight;
    private final Region content;

    public ScaledCanvas(double designWidth, double designHeight, Region content) {
        this.designWidth = designWidth;
        this.designHeight = designHeight;
        this.content = content;

        content.setManaged(false);
        content.setMinSize(designWidth, designHeight);
        content.setPrefSize(designWidth, designHeight);
        content.setMaxSize(designWidth, designHeight);
        getChildren().add(content);
    }

    @Override
    protected void layoutChildren() {
        double scale = Math.min(getWidth() / designWidth, getHeight() / designHeight);
        if (scale <= 0) {
            return;
        }
        // node di-scale terhadap titik tengahnya, jadi cukup meletakkannya di tengah area
        content.resizeRelocate((getWidth() - designWidth) / 2, (getHeight() - designHeight) / 2,
                designWidth, designHeight);
        content.setScaleX(scale);
        content.setScaleY(scale);
    }

    @Override
    protected double computePrefWidth(double height) {
        return designWidth;
    }

    @Override
    protected double computePrefHeight(double width) {
        return designHeight;
    }

    @Override
    protected double computeMinWidth(double height) {
        return 0;
    }

    @Override
    protected double computeMinHeight(double width) {
        return 0;
    }
}