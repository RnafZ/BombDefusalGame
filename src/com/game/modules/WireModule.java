package com.game.modules;

import com.game.core.Bomb;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

/**
 * Modul Wires (manual 2.1): 3, 4, atau 6 kabel berwarna. Pemain memotong kabel
 * sesuai aturan jumlah kabel. Memotong kabel yang salah memberi strike.
 */
public class WireModule extends AbstractModule {

    public enum WireColor { RED, BLUE, YELLOW, WHITE, BLACK }

    private static final int[] WIRE_COUNTS = {3, 4, 6};

    private final Random random;
    private final List<WireColor> wires = new ArrayList<>();
    private boolean[] cut = new boolean[0];
    private Set<Integer> requiredCuts = new TreeSet<>();

    public WireModule(Bomb bomb, Random random) {
        super(bomb, ModuleType.WIRES);
        this.random = random;
    }

    @Override
    public void generatePuzzle() {
        int count = WIRE_COUNTS[random.nextInt(WIRE_COUNTS.length)];
        WireColor[] colors = WireColor.values();
        wires.clear();
        for (int i = 0; i < count; i++) {
            wires.add(colors[random.nextInt(colors.length)]);
        }
        cut = new boolean[count];
        requiredCuts = determineRequiredCuts(wires, getBomb().isLastDigitOdd());
    }

    /**
     * Memotong kabel pada indeks tertentu (mulai 0, dari atas).
     * Kabel yang sudah terpotong tidak dapat dipotong lagi.
     */
    public ActionResult cutWire(int index) {
        if (!isInteractive() || index < 0 || index >= cut.length || cut[index]) {
            return ActionResult.IGNORED;
        }
        cut[index] = true;
        if (!requiredCuts.contains(index)) {
            triggerStrike();
            return ActionResult.STRIKE;
        }
        if (allRequiredWiresCut()) {
            markSolved();
            return ActionResult.SOLVED;
        }
        return ActionResult.PROGRESS;
    }

    private boolean allRequiredWiresCut() {
        for (int index : requiredCuts) {
            if (!cut[index]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Menerapkan aturan manual 2.1. Aturan diperiksa berurutan; yang pertama cocok dipakai.
     * Indeks dimulai dari 0 (kabel pertama = 0).
     */
    static Set<Integer> determineRequiredCuts(List<WireColor> wires, boolean lastDigitOdd) {
        int count = wires.size();
        WireColor last = wires.get(count - 1);
        Set<Integer> result = new TreeSet<>();

        switch (count) {
            case 3 -> {
                if (countOf(wires, WireColor.RED) == 0) {
                    result.add(1);
                } else if (last == WireColor.WHITE) {
                    result.add(2);
                } else if (countOf(wires, WireColor.BLUE) > 1) {
                    result.add(wires.lastIndexOf(WireColor.BLUE));
                } else {
                    result.add(0);
                }
            }
            case 4 -> {
                if (countOf(wires, WireColor.RED) > 1 && lastDigitOdd) {
                    result.add(wires.lastIndexOf(WireColor.RED));
                } else if (last == WireColor.YELLOW && countOf(wires, WireColor.RED) == 0) {
                    result.add(0);
                } else if (countOf(wires, WireColor.BLUE) == 1) {
                    result.add(0);
                } else if (countOf(wires, WireColor.YELLOW) > 1) {
                    result.add(3);
                } else {
                    for (int i = 0; i < count; i++) {
                        result.add(i);
                    }
                }
            }
            case 6 -> {
                if (countOf(wires, WireColor.YELLOW) == 0 && lastDigitOdd) {
                    result.add(1);
                    result.add(2);
                } else if (countOf(wires, WireColor.YELLOW) == 1 && countOf(wires, WireColor.WHITE) > 1) {
                    result.add(3);
                } else if (countOf(wires, WireColor.RED) == 0) {
                    result.add(5);
                } else if (countOf(wires, WireColor.BLUE) == 3) {
                    addFirstIndexes(result, wires, WireColor.BLUE, 2);
                } else {
                    result.add(1);
                    result.add(3);
                }
            }
            default -> throw new IllegalArgumentException(
                    "Manual hanya mengatur 3, 4, atau 6 kabel, diterima: " + count);
        }
        return result;
    }

    private static int countOf(List<WireColor> wires, WireColor color) {
        return (int) wires.stream().filter(wire -> wire == color).count();
    }

    private static void addFirstIndexes(Set<Integer> target, List<WireColor> wires, WireColor color, int limit) {
        for (int i = 0; i < wires.size() && target.size() < limit; i++) {
            if (wires.get(i) == color) {
                target.add(i);
            }
        }
    }

    public List<WireColor> getWires() { return List.copyOf(wires); }
    public boolean isCut(int index) { return index >= 0 && index < cut.length && cut[index]; }
    Set<Integer> getRequiredCuts() { return new TreeSet<>(requiredCuts); }
}
