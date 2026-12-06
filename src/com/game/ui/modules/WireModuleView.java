package com.game.ui.modules;

import com.game.core.SoundManager;
import com.game.modules.ActionResult;
import com.game.modules.WireModule;
import com.game.modules.WireModule.WireColor;
import com.game.ui.Resources;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Tampilan modul Wires: kabel disusun vertikal, klik sebuah kabel untuk memotongnya. */
public class WireModuleView extends ModuleView {
    private static final double NATIVE_WIDTH = 1774;

    /** Area kabel yang terlihat pada gambar asli (1774x887); sisanya margin transparan. */
    private static final Rectangle2D WIRE_REGION = new Rectangle2D(32, 311, 1711, 245);

    /**
     * Tinggi konektor relatif terhadap ketebalan kabel (wireHeight). PERLU DIVERIFIKASI secara visual
     * terhadap aset asli w08_connector.png begitu file sebenarnya tersedia; nilai ini adalah perkiraan
     * awal yang membuat konektor terlihat sedikit lebih tebal daripada garis kabel, seperti pada
     * gambar referensi yang dilampirkan.
     */
    private static final double CONNECTOR_HEIGHT_SCALE = 1.6;

    /**
     * Titik sambung visual konektor, sebagai fraksi lebar gambar w08_connector.png (diukur dari sisi
     * kiri gambar, sebelum pencerminan untuk konektor kiri). Gambar referensi yang dilampirkan
     * (749x421) sudah menggambar sepotong kabel generik menyatu dengan rumah konektor: kabel tipis itu
     * berhenti dan rumah konektor mulai melebar di sekitar x=200px, yaitu 200/749 ≈ 0.267 dari lebar
     * gambar. Titik itulah yang dipakai sebagai anchor ujung kabel asli (w02_wire_red.png dkk), bukan
     * tepi kiri/kanan gambar konektor apa adanya, supaya kabel berwarna benar-benar masuk ke bawah
     * rumah konektor (bukan hanya menyentuh tepinya) dan terlihat menyatu, bukan mengambang.
     * <p>
     * PERLU DIVERIFIKASI ulang terhadap file w08_connector.png yang sebenarnya begitu tersedia, karena
     * nilai ini diukur dari gambar referensi, bukan aset asli proyek.
     */
    private static final double CONNECTOR_SEAM_X_FRACTION = 200.0 / 749.0;

    /**
     * Titik tengah vertikal konten konektor (bagian yang benar-benar buram), sebagai fraksi tinggi
     * gambar. Diukur dari bounding box piksel non-transparan pada gambar referensi (atas=87, bawah=315,
     * dari total tinggi 421), sehingga (87+315)/2/421 ≈ 0.477 — sedikit di atas setengah tinggi gambar,
     * karena margin transparan di bawah sedikit lebih besar daripada di atas. Dipakai agar pusat visual
     * konektor, bukan pusat kotak gambar, sejajar dengan garis tengah kabel.
     * PERLU DIVERIFIKASI ulang terhadap aset asli.
     */
    private static final double CONNECTOR_CONTENT_CENTER_Y_FRACTION = 201.0 / 421.0;

    private static final Map<WireColor, String> FILE_PREFIX = new EnumMap<>(WireColor.class);

    static {
        FILE_PREFIX.put(WireColor.RED, "w02_wire_red");
        FILE_PREFIX.put(WireColor.BLUE, "w03_wire_blue");
        FILE_PREFIX.put(WireColor.YELLOW, "w04_wire_yellow");
        FILE_PREFIX.put(WireColor.WHITE, "w05_wire_white");
        FILE_PREFIX.put(WireColor.BLACK, "w06_wire_black");
    }

    private final WireModule module;
    private final List<ImageView> wireViews = new ArrayList<>();
    private final List<Image> cutImages = new ArrayList<>();
    private final List<Region> hitAreas = new ArrayList<>();
    private final List<ImageView> connectorViews = new ArrayList<>();

    public WireModuleView(WireModule module, Rectangle2D slot) {
        super(module, slot);
        this.module = module;
        buildWires();
    }

    private void buildWires() {
        Rectangle2D area = contentArea();
        List<WireColor> wires = module.getWires();
        double rowHeight = area.getHeight() / wires.size();
        double aspect = WIRE_REGION.getWidth() / WIRE_REGION.getHeight();

        // Aset konektor dimuat sekali untuk mengetahui rasio aspeknya, lalu dipakai untuk menyisakan
        // ruang di kedua sisi area kabel agar konektor tidak pernah keluar dari slot modul, berapa pun
        // jumlah kabelnya (3, 4, atau 6).
        Image connectorSample = Resources.loadImage(Resources.WIRE_CONNECTOR);
        double connectorAspect = connectorSample.getWidth() / connectorSample.getHeight();
        double connectorWidthPerWireWidth = CONNECTOR_HEIGHT_SCALE * connectorAspect / aspect;

        // Konektor kini TUMPANG TINDIH dengan ujung kabel sejauh CONNECTOR_SEAM_X_FRACTION dari lebar
        // konektor (lihat createConnectorView/placeConnector), bukan hanya menempel di tepinya. Jadi
        // bagian konektor yang benar-benar menjorok KELUAR dari ujung kabel hanya (1 - seam) dari lebar
        // konektor; itulah yang perlu disediakan ruangnya di kedua sisi area modul.
        double reserveFactor = connectorWidthPerWireWidth * (1 - CONNECTOR_SEAM_X_FRACTION);

        double maxWireWidthForArea = area.getWidth() / (1 + 2 * reserveFactor);
        double wireWidth = Math.min(maxWireWidthForArea, rowHeight * aspect * 1.1);
        double wireHeight = wireWidth / aspect;

        for (int i = 0; i < wires.size(); i++) {
            WireColor color = wires.get(i);
            double rowY = area.getMinY() + i * rowHeight;
            double wireStartX = area.getMinX() + (area.getWidth() - wireWidth) / 2;
            double wireEndX = wireStartX + wireWidth;
            double wireCenterY = rowY + rowHeight / 2;

            Image normal = Resources.loadCroppedImage(
                    imagePath(FILE_PREFIX.get(color) + ".png"), NATIVE_WIDTH, WIRE_REGION, wireWidth);
            cutImages.add(Resources.loadCroppedImage(
                    imagePath("w09_wire_" + color.name().toLowerCase() + "_cut.png"),
                    NATIVE_WIDTH, WIRE_REGION, wireWidth));

            ImageView wireView = Resources.createCroppedView(normal, NATIVE_WIDTH, WIRE_REGION, wireWidth);
            wireView.relocate(wireStartX, rowY + (rowHeight - wireHeight) / 2);
            wireView.setMouseTransparent(true);
            wireViews.add(wireView);

            // Dua konektor per kabel. Posisinya dihitung langsung dari wireStartX/wireEndX/wireCenterY
            // di atas (titik anchor yang sama dipakai wireView dan hitArea), bukan koordinat terpisah,
            // sehingga kabel dan konektor selalu terhubung pada baris dan skala yang sama.
            ImageView leftConnector = createConnectorView(wireHeight);
            // Aset referensi menunjukkan sambungan kabel di sisi kiri gambar dan ujung konektor di sisi
            // kanan; konektor kiri dicerminkan horizontal agar sambungannya menghadap ke kabel (kanan)
            // dan ujungnya menghadap keluar (kiri). PERLU DIVERIFIKASI terhadap bentuk asli aset.
            leftConnector.setScaleX(-1);
            placeLeftConnector(leftConnector, wireStartX, wireCenterY);
            connectorViews.add(leftConnector);

            ImageView rightConnector = createConnectorView(wireHeight);
            placeRightConnector(rightConnector, wireEndX, wireCenterY);
            connectorViews.add(rightConnector);

            // Satu baris penuh dapat diklik agar kabel tipis tetap mudah ditekan.
            Region hitArea = new Region();
            hitArea.getStyleClass().add("wire-hit-area");
            hitArea.relocate(area.getMinX(), rowY);
            hitArea.setPrefSize(area.getWidth(), rowHeight);
            final int index = i;
            hitArea.setOnMouseClicked(event -> cutWire(index));
            hitAreas.add(hitArea);

            // Urutan layer: garis kabel PALING BAWAH, lalu konektor DI ATASNYA (menutupi ujung kabel
            // yang tumpang tindih sehingga potongan tepi kabel tidak terlihat), lalu area interaksi
            // (transparan) paling atas agar klik/hover tetap berfungsi seperti sebelumnya.
            addContent(wireView, leftConnector, rightConnector, hitArea);
        }
    }

    /**
     * Menempatkan konektor kanan sehingga titik sambung visualnya (CONNECTOR_SEAM_X_FRACTION dari
     * tepi kiri gambar asli) persis berada di ujung kanan kabel (wireEndX). Akibatnya konektor
     * menjorok ke kanan (keluar dari kabel) dan tumpang tindih ke kiri (menutupi ujung kabel), alih-alih
     * hanya ditempel bersebelahan, sehingga tidak ada celah maupun kesan mengambang.
     */
    private void placeRightConnector(ImageView connector, double wireEndX, double wireCenterY) {
        double seamX = connector.getFitWidth() * CONNECTOR_SEAM_X_FRACTION;
        connector.relocate(wireEndX - seamX, connectorY(connector, wireCenterY));
    }

    /**
     * Sama seperti {@link #placeRightConnector}, tetapi untuk konektor kiri yang sudah dicerminkan
     * (scaleX = -1). Setelah dicerminkan, titik sambung yang semula berjarak
     * CONNECTOR_SEAM_X_FRACTION dari tepi kiri gambar asli kini berjarak sejauh itu dari tepi KANAN
     * kotak tampilnya, sehingga perlu dihitung dari sisi yang berlawanan.
     */
    private void placeLeftConnector(ImageView connector, double wireStartX, double wireCenterY) {
        double seamXFromRight = connector.getFitWidth() * CONNECTOR_SEAM_X_FRACTION;
        double boxLeft = wireStartX - (connector.getFitWidth() - seamXFromRight);
        connector.relocate(boxLeft, connectorY(connector, wireCenterY));
    }

    /** Y tempat konektor direlokasi agar pusat visual kontennya (bukan pusat kotak gambar) sejajar wire. */
    private double connectorY(ImageView connector, double wireCenterY) {
        return wireCenterY - connector.getFitHeight() * CONNECTOR_CONTENT_CENTER_Y_FRACTION;
    }

    /**
     * Membuat satu ImageView konektor berdasarkan ketebalan kabel (wireHeight), dengan rasio aspek
     * aset w08_connector.png dijaga agar tidak terdistorsi. Method ini dipakai kembali untuk kedua
     * ujung setiap kabel, sehingga ukuran seluruh konektor selalu konsisten.
     */
    private ImageView createConnectorView(double wireHeight) {
        Image sample = Resources.loadImage(Resources.WIRE_CONNECTOR);
        double connectorAspect = sample.getWidth() / sample.getHeight();
        double height = wireHeight * CONNECTOR_HEIGHT_SCALE;
        double width = height * connectorAspect;

        ImageView view = new ImageView(Resources.loadImage(Resources.WIRE_CONNECTOR, width * 1.5));
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.setMouseTransparent(true);
        return view;
    }

    private void cutWire(int index) {
        ActionResult result = module.cutWire(index);
        if (result == ActionResult.IGNORED) {
            return;
        }
        // Kabel memang terpotong untuk hasil apa pun; strike dan solved diputar oleh BombPanelView.
        SoundManager.playCutwire();
        wireViews.get(index).setImage(cutImages.get(index));
        hitAreas.get(index).setMouseTransparent(true);
        handleResult(result);
    }
}
