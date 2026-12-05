package com.game.core;

import com.game.modules.GameModule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * Model bom: serial number, baterai, port, indikator, strike, dan daftar modul.
 * Semua data dibangkitkan sekali saat bomb dibuat dan hanya dapat dibaca dari luar (encapsulation).
 */
public class Bomb {

    public static final int MAX_STRIKES = 3;

    private static final String SERIAL_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final String[] PORT_NAMES = {"DVI-D", "Parallel", "PS/2", "RJ-45", "Serial", "Stereo RCA"};
    private static final String[] INDICATOR_LABELS =
            {"SND", "CLR", "CAR", "IND", "FRQ", "SIG", "NSA", "MSA", "TRN", "BOB", "FRK"};

    private final String serialNumber;
    private final int batteryAA;
    private final int batteryD;
    private final List<String> ports = new ArrayList<>();
    private final Map<String, Boolean> indicators = new LinkedHashMap<>();
    private final List<GameModule> modules = new ArrayList<>();

    private int strikes;
    private boolean active = true;
    private boolean exploded;
    private IntConsumer onStrikeCallback;
    private Runnable onBombExplodedCallback;
    private IntSupplier timeProvider = () -> 0;

    public Bomb() {
        this(new Random());
    }

    public Bomb(Random random) {
        this.serialNumber = generateSerialNumber(random);
        this.batteryAA = random.nextInt(3);
        this.batteryD = random.nextInt(2);
        generateIndicators(random);
        generatePorts(random);
    }

    /** Lima karakter acak ditambah satu digit di akhir, agar aturan ganjil/genap selalu dapat dievaluasi. */
    private static String generateSerialNumber(Random random) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            builder.append(SERIAL_CHARS.charAt(random.nextInt(SERIAL_CHARS.length())));
        }
        builder.append(random.nextInt(10));
        return builder.toString();
    }

    private void generatePorts(Random random) {
        for (String port : PORT_NAMES) {
            if (random.nextDouble() < 0.3) {
                ports.add(port);
            }
        }
    }

    private void generateIndicators(Random random) {
        List<String> labels = new ArrayList<>(Arrays.asList(INDICATOR_LABELS));
        Collections.shuffle(labels, random);
        int count = 2 + random.nextInt(2);
        for (int i = 0; i < count; i++) {
            indicators.put(labels.get(i), random.nextBoolean());
        }
    }

    // ---------- Pertanyaan yang dipakai aturan modul ----------

    public boolean isLastDigitOdd() {
        char lastChar = serialNumber.charAt(serialNumber.length() - 1);
        return Character.isDigit(lastChar) && (lastChar - '0') % 2 != 0;
    }

    public boolean hasVowelInSerial() {
        return serialNumber.matches(".*[AEIOU].*");
    }

    public boolean isIndicatorLit(String indicator) {
        return indicators.getOrDefault(indicator, false);
    }

    public boolean hasPort(String port) {
        return ports.contains(port);
    }

    // ---------- Modul ----------

    public void addModule(GameModule module) {
        modules.add(module);
    }

    public boolean areAllModulesSolved() {
        return !modules.isEmpty() && modules.stream().allMatch(GameModule::isSolved);
    }

    public int getSolvedModuleCount() {
        return (int) modules.stream().filter(GameModule::isSolved).count();
    }

    // ---------- Strike dan status ----------

    /**
     * Menambah satu strike. Callback strike dipanggil lebih dulu agar timer dapat dipercepat,
     * lalu callback ledakan dipanggil tepat satu kali ketika strike mencapai batas.
     * Diabaikan jika bomb sudah tidak aktif.
     */
    public void addStrike() {
        if (!active || exploded) {
            return;
        }
        strikes++;
        if (onStrikeCallback != null) {
            onStrikeCallback.accept(strikes);
        }
        if (strikes >= MAX_STRIKES && active) {
            exploded = true;
            if (onBombExplodedCallback != null) {
                onBombExplodedCallback.run();
            }
        }
    }

    /** Mematikan bomb: setelah ini strike dan interaksi modul tidak lagi diproses. */
    public void deactivate() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isExploded() {
        return exploded;
    }

    public void setOnStrikeCallback(IntConsumer callback) {
        this.onStrikeCallback = callback;
    }

    public void setOnBombExplodedCallback(Runnable callback) {
        this.onBombExplodedCallback = callback;
    }

    /** Sumber sisa waktu (detik) dari timer; dipakai modul Button untuk membaca digit timer. */
    public void setTimeProvider(IntSupplier provider) {
        this.timeProvider = provider;
    }

    public int getRemainingSeconds() {
        return timeProvider.getAsInt();
    }

    // ---------- Getter ----------

    public List<GameModule> getModules() { return Collections.unmodifiableList(modules); }
    public String getSerialNumber() { return serialNumber; }
    public int getBatteryAA() { return batteryAA; }
    public int getBatteryD() { return batteryD; }
    public int getTotalBatteries() { return batteryAA + batteryD; }
    public Map<String, Boolean> getIndicators() { return Collections.unmodifiableMap(indicators); }
    public List<String> getPorts() { return Collections.unmodifiableList(ports); }
    public int getStrikes() { return strikes; }
    public int getMaxStrikes() { return MAX_STRIKES; }
}
