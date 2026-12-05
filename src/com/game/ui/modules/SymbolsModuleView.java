package com.game.ui.modules;

import com.game.core.SoundManager;
import com.game.modules.ActionResult;
import com.game.modules.SymbolsModule;
import com.game.modules.SymbolsModule.SymbolId;
import com.game.ui.Resources;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;

import java.util.ArrayList;
import java.util.List;

/** Tampilan modul Symbols: empat tile berisi simbol; tile yang benar ditekan menyala cyan. */
public class SymbolsModuleView extends ModuleView {
    private static final double SYMBOL_NATIVE_WIDTH = 256;

    /** Glyph pada file simbol (256x256) kecil dan berada di tengah; bagian ini memuat semua glyph. */
    private static final Rectangle2D GLYPH_REGION = new Rectangle2D(83, 83, 88, 88);
    private static final double TILE_NATIVE_WIDTH = 1254;
    private static final double GLYPH_RATIO = 0.55;

    private final SymbolsModule module;
    private final List<ImageView> highlights = new ArrayList<>();

    public SymbolsModuleView(SymbolsModule module, Rectangle2D slot) {
        super(module, slot);
        this.module = module;

        Rectangle2D area = contentArea();
        double tile = Math.min(area.getWidth(), area.getHeight()) / 2;
        double originX = area.getMinX() + (area.getWidth() - 2 * tile) / 2;
        double originY = area.getMinY() + (area.getHeight() - 2 * tile) / 2;

        List<SymbolId> symbols = module.getDisplayedSymbols();
        for (int position = 0; position < symbols.size(); position++) {
            double x = originX + (position % 2) * tile;
            double y = originY + (position / 2) * tile;
            addTile(position, symbols.get(position), x, y, tile);
        }
    }

    private void addTile(int position, SymbolId symbol, double x, double y, double tile) {
        ImageView tileView = Resources.createImageView(imagePath("sy02_tile.png"), tile);
        tileView.relocate(x, y);
        tileView.setMouseTransparent(true);

        double glyphSize = tile * GLYPH_RATIO;
        Image glyphImage = Resources.loadCroppedImage(
                imagePath("sy03_symbols/" + symbol.getFileName()), SYMBOL_NATIVE_WIDTH, GLYPH_REGION, glyphSize);
        ImageView glyphView = Resources.createCroppedView(glyphImage, SYMBOL_NATIVE_WIDTH, GLYPH_REGION, glyphSize);
        glyphView.relocate(x + (tile - glyphSize) / 2, y + (tile - glyphSize) / 2);
        glyphView.setMouseTransparent(true);

        ImageView highlight = Resources.createImageView(imagePath("sy05_highlight.png"), tile);
        highlight.relocate(x, y);
        highlight.setVisible(false);
        highlight.setMouseTransparent(true);
        highlights.add(highlight);

        Region hitArea = new Region();
        hitArea.getStyleClass().add("symbol-hit-area");
        hitArea.relocate(x + tile * 0.06, y + tile * 0.06);
        hitArea.setPrefSize(tile * 0.88, tile * 0.88);
        hitArea.setOnMouseClicked(event -> pressTile(position));

        addContent(tileView, glyphView, highlight, hitArea);
    }

    private void pressTile(int position) {
        ActionResult result = module.pressSymbol(position);
        if (result == ActionResult.PROGRESS || result == ActionResult.SOLVED) {
            highlights.get(position).setVisible(true);
        }
        // Tekanan benar -> press. Salah/selesai diputar oleh BombPanelView (strike/solved) tanpa press.
        if (result == ActionResult.PROGRESS) {
            SoundManager.playPress();
        }
        handleResult(result);
    }
}
