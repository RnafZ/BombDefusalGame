package com.game.modules;

import com.game.core.Bomb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Modul Subject of Memory (manual 2.4): lima tahap. Setiap tahap menampilkan angka layar (1 sampai 4)
 * dan empat tombol berlabel acak. Aturan tahap bergantung pada posisi atau label tombol yang
 * ditekan pada tahap sebelumnya. Posisi dihitung dari kiri (1 sampai 4).
 *
 * Manual tidak menjelaskan akibat salah tekan; modul ini mengikuti game aslinya:
 * strike lalu kembali ke tahap 1 dengan layar baru.
 */
public class MemoryModule extends AbstractModule {

    public static final int STAGE_COUNT = 5;
    public static final int BUTTON_COUNT = 4;

    private final Random random;
    private int stage = 1;
    private int displayNumber;
    private int[] labels = new int[BUTTON_COUNT];
    private final int[] pressedPosition = new int[STAGE_COUNT + 1];
    private final int[] pressedLabel = new int[STAGE_COUNT + 1];

    public MemoryModule(Bomb bomb, Random random) {
        super(bomb, ModuleType.MEMORY);
        this.random = random;
    }

    @Override
    public void generatePuzzle() {
        stage = 1;
        startRound();
    }

    /** Menyiapkan angka layar dan label tombol baru untuk tahap saat ini. */
    private void startRound() {
        displayNumber = 1 + random.nextInt(BUTTON_COUNT);
        List<Integer> shuffled = new ArrayList<>(List.of(1, 2, 3, 4));
        Collections.shuffle(shuffled, random);
        labels = shuffled.stream().mapToInt(Integer::intValue).toArray();
    }

    /** Menekan tombol pada posisi 1 sampai 4 (dari kiri). */
    public ActionResult pressButton(int position) {
        if (!isInteractive() || position < 1 || position > BUTTON_COUNT) {
            return ActionResult.IGNORED;
        }
        if (position != getExpectedPosition()) {
            stage = 1;
            startRound();
            triggerStrike();
            return ActionResult.STRIKE;
        }
        pressedPosition[stage] = position;
        pressedLabel[stage] = labels[position - 1];
        if (stage == STAGE_COUNT) {
            markSolved();
            return ActionResult.SOLVED;
        }
        stage++;
        startRound();
        return ActionResult.PROGRESS;
    }

    /** Posisi tombol yang benar pada tahap dan layar saat ini, sesuai tabel manual 2.4. */
    int getExpectedPosition() {
        return switch (stage) {
            case 1 -> pick(2, 2, 3, 4);
            case 2 -> pick(positionOfLabel(4), pressedPosition[1], 1, pressedPosition[1]);
            case 3 -> pick(positionOfLabel(pressedLabel[2]), positionOfLabel(pressedLabel[1]),
                    3, positionOfLabel(4));
            case 4 -> pick(pressedPosition[1], 1, pressedPosition[2], pressedPosition[2]);
            default -> pick(positionOfLabel(pressedLabel[1]), positionOfLabel(pressedLabel[2]),
                    positionOfLabel(pressedLabel[4]), positionOfLabel(pressedLabel[3]));
        };
    }

    /** Memilih salah satu dari empat jawaban sesuai angka layar (layar 1 sampai 4). */
    private int pick(int forScreen1, int forScreen2, int forScreen3, int forScreen4) {
        return switch (displayNumber) {
            case 1 -> forScreen1;
            case 2 -> forScreen2;
            case 3 -> forScreen3;
            default -> forScreen4;
        };
    }

    private int positionOfLabel(int label) {
        for (int i = 0; i < labels.length; i++) {
            if (labels[i] == label) {
                return i + 1;
            }
        }
        throw new IllegalStateException("Label tidak ditemukan: " + label);
    }

    /** Tahap saat ini, 1 sampai 5. */
    public int getStage() { return stage; }
    public int getDisplayNumber() { return displayNumber; }
    public int getButtonLabel(int position) { return labels[position - 1]; }
}
