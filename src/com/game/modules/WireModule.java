package com.game.modules;

import com.game.core.Bomb;
import java.util.*;

public class WireModule extends AbstractModule {
    public enum WireColor {
        RED, BLUE, YELLOW, WHITE, BLACK
    }

    private List<WireColor> wires;
    private boolean[] cutStatus;
    private int correctWireIndex;

    public WireModule(Bomb bomb) {
        super(bomb);
        generatePuzzle();
    }

    @Override
    public String getModuleId() {
        return "WIRE";
    }

    @Override
    public String getModuleName() {
        return "On the Subject of Wires";
    }

    @Override
    public void generatePuzzle() {
        Random rand = new Random();
        int wireCount = 3 + rand.nextInt(4); // Acak 3 sampai 6 kabel
        wires = new ArrayList<>();
        cutStatus = new boolean[wireCount];

        WireColor[] colors = WireColor.values();
        for (int i = 0; i < wireCount; i++) {
            wires.add(colors[rand.nextInt(colors.length)]);
        }

        this.correctWireIndex = calculateCorrectWireIndex();
    }

    // Method ini dipanggil oleh UI JavaFX saat pemain memotong kabel ke-index (mulai dari 0)
    public boolean cutWire(int index) {
        if (solved || index < 0 || index >= wires.size() || cutStatus[index]) {
            return false;
        }

        cutStatus[index] = true; // Tandai kabel sudah terpotong

        if (index == correctWireIndex) {
            markSolved(); // Benar -> modul selesai!
            return true;
        } else {
            triggerStrike(); // Salah -> tambah strike!
            return false;
        }
    }

    // Logika aturan pemotongan kabel sesuai Manual (3, 4, 5, dan 6 kabel)
    private int calculateCorrectWireIndex() {
        int count = wires.size();
        boolean isLastDigitOdd = bomb.isLastDigitOdd();

        if (count == 3) {
            if (!wires.contains(WireColor.RED)) return 1; // Kabel ke-2
            if (wires.get(2) == WireColor.WHITE) return 2; // Kabel terakhir
            if (countColor(WireColor.BLUE) > 1) return lastIndexOf(WireColor.BLUE);
            return 2;
        } 
        else if (count == 4) {
            if (countColor(WireColor.RED) > 1 && isLastDigitOdd) return lastIndexOf(WireColor.RED);
            if (wires.get(3) == WireColor.YELLOW && countColor(WireColor.RED) == 0) return 0; // Kabel ke-1
            if (countColor(WireColor.BLUE) == 1) return 0;
            if (countColor(WireColor.YELLOW) > 1) return 3; // Kabel terakhir
            return 1; // Kabel ke-2
        } 
        else if (count == 5) {
            if (wires.get(4) == WireColor.BLACK && isLastDigitOdd) return 3; // Kabel ke-4
            if (countColor(WireColor.RED) == 1 && countColor(WireColor.YELLOW) > 1) return 0;
            if (countColor(WireColor.BLACK) == 0) return 1;
            return 0;
        } 
        else { // 6 kabel
            if (countColor(WireColor.YELLOW) == 0 && isLastDigitOdd) return 2; // Kabel ke-3
            if (countColor(WireColor.YELLOW) == 1 && countColor(WireColor.WHITE) > 1) return 3; // Kabel ke-4
            if (countColor(WireColor.RED) == 0) return 5; // Kabel terakhir
            return 3; // Kabel ke-4
        }
    }

    private int countColor(WireColor target) {
        return (int) wires.stream().filter(c -> c == target).count();
    }

    private int lastIndexOf(WireColor target) {
        return wires.lastIndexOf(target);
    }

    // Getter untuk dibaca oleh UI JavaFX Member 2
    public List<WireColor> getWires() {
        return Collections.unmodifiableList(wires);
    }

    public boolean isWireCut(int index) {
        return cutStatus[index];
    }
}