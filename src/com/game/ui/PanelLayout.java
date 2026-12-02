package com.game.ui;

import javafx.geometry.Rectangle2D;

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

    private PanelLayout() {
    }
}