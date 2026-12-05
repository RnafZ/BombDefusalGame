package com.game.modules;

import com.game.core.Bomb;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Modul Simon Says (manual 2.3). Warna yang berkedip harus dipetakan ke warna yang ditekan
 * berdasarkan tabel manual (ada tidaknya huruf vokal pada serial number dan jumlah strike).
 * Permainan terdiri dari {@value #STAGE_COUNT} tahap; urutan kedipan bertambah satu per tahap.
 */
public class SimonSaysModule extends AbstractModule {

    /** Urutan enum ini sama dengan urutan kolom pada tabel manual: Merah, Biru, Hijau, Kuning. */
    public enum SimonColor { RED, BLUE, GREEN, YELLOW }

    public static final int STAGE_COUNT = 3;
    public static final int FIRST_SEQUENCE_LENGTH = 3;

    private static final SimonColor R = SimonColor.RED;
    private static final SimonColor B = SimonColor.BLUE;
    private static final SimonColor G = SimonColor.GREEN;
    private static final SimonColor Y = SimonColor.YELLOW;

    /** [jumlah strike][warna berkedip] -> warna yang harus ditekan, jika serial memiliki huruf vokal. */
    private static final SimonColor[][] VOWEL_TABLE = {
            {B, R, Y, G},
            {Y, G, B, R},
            {G, R, Y, B}
    };

    /** Sama seperti di atas untuk serial tanpa huruf vokal. */
    private static final SimonColor[][] NO_VOWEL_TABLE = {
            {B, Y, G, R},
            {R, B, Y, G},
            {Y, G, B, R}
    };

    private final Random random;
    private final List<SimonColor> fullSequence = new ArrayList<>();
    private int stage;      // 0 sampai STAGE_COUNT - 1
    private int inputIndex; // posisi input pemain dalam urutan tahap ini

    public SimonSaysModule(Bomb bomb, Random random) {
        super(bomb, ModuleType.SIMON_SAYS);
        this.random = random;
    }

    @Override
    public void generatePuzzle() {
        fullSequence.clear();
        int totalLength = FIRST_SEQUENCE_LENGTH + STAGE_COUNT - 1;
        for (int i = 0; i < totalLength; i++) {
            fullSequence.add(SimonColor.values()[random.nextInt(SimonColor.values().length)]);
        }
        stage = 0;
        inputIndex = 0;
    }

    /** Warna yang harus ditekan untuk satu kedipan, berdasarkan jumlah strike saat ini. */
    public SimonColor getColorToPress(SimonColor flashed) {
        int strikeRow = Math.min(getBomb().getStrikes(), VOWEL_TABLE.length - 1);
        SimonColor[][] table = getBomb().hasVowelInSerial() ? VOWEL_TABLE : NO_VOWEL_TABLE;
        return table[strikeRow][flashed.ordinal()];
    }

    public ActionResult press(SimonColor pressed) {
        if (!isInteractive()) {
            return ActionResult.IGNORED;
        }
        List<SimonColor> sequence = getCurrentSequence();
        if (pressed != getColorToPress(sequence.get(inputIndex))) {
            inputIndex = 0; // setelah strike pemain mengulang urutan dari awal
            triggerStrike();
            return ActionResult.STRIKE;
        }
        inputIndex++;
        if (inputIndex < sequence.size()) {
            return ActionResult.PROGRESS;
        }
        if (stage == STAGE_COUNT - 1) {
            markSolved();
            return ActionResult.SOLVED;
        }
        stage++;
        inputIndex = 0;
        return ActionResult.PROGRESS;
    }

    /** Urutan kedipan yang ditampilkan pada tahap saat ini. */
    public List<SimonColor> getCurrentSequence() {
        return List.copyOf(fullSequence.subList(0, FIRST_SEQUENCE_LENGTH + stage));
    }

    /** Tahap saat ini, mulai 0. */
    public int getStage() { return stage; }
}
