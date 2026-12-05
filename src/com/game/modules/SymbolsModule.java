package com.game.modules;

import com.game.core.Bomb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Modul Simbol/Keypads (manual 2.6). Empat simbol berasal dari satu kolom tabel manual;
 * pemain menekan keempatnya sesuai urutan di kolom itu (atas ke bawah).
 */
public class SymbolsModule extends AbstractModule {

    /** Satu simbol pada tabel manual, ditunjuk oleh nomor kolom dan baris (mulai 1). */
    public record SymbolId(int column, int row) {

        /** Nama file gambar simbol, misalnya "sy03_c01_r01.png". */
        public String getFileName() {
            return String.format("sy03_c%02d_r%02d.png", column, row);
        }
    }

    public static final int COLUMN_COUNT = 6;
    public static final int ROW_COUNT = 7;
    public static final int SYMBOLS_PER_PUZZLE = 4;

    private final Random random;
    private final List<SymbolId> correctOrder = new ArrayList<>();
    private final List<SymbolId> displayedSymbols = new ArrayList<>();
    private boolean[] pressed = new boolean[SYMBOLS_PER_PUZZLE];
    private int nextIndex;

    public SymbolsModule(Bomb bomb, Random random) {
        super(bomb, ModuleType.SYMBOLS);
        this.random = random;
    }

    @Override
    public void generatePuzzle() {
        int column = 1 + random.nextInt(COLUMN_COUNT);

        List<Integer> rows = new ArrayList<>();
        for (int row = 1; row <= ROW_COUNT; row++) {
            rows.add(row);
        }
        Collections.shuffle(rows, random);
        List<Integer> chosenRows = new ArrayList<>(rows.subList(0, SYMBOLS_PER_PUZZLE));
        Collections.sort(chosenRows); // urutan di kolom = urutan tekan yang benar

        correctOrder.clear();
        for (int row : chosenRows) {
            correctOrder.add(new SymbolId(column, row));
        }
        displayedSymbols.clear();
        displayedSymbols.addAll(correctOrder);
        Collections.shuffle(displayedSymbols, random);

        pressed = new boolean[SYMBOLS_PER_PUZZLE];
        nextIndex = 0;
    }

    /** Menekan simbol pada posisi layar tertentu (0 sampai 3: kiri-atas, kanan-atas, kiri-bawah, kanan-bawah). */
    public ActionResult pressSymbol(int position) {
        if (!isInteractive() || position < 0 || position >= SYMBOLS_PER_PUZZLE || pressed[position]) {
            return ActionResult.IGNORED;
        }
        if (!displayedSymbols.get(position).equals(correctOrder.get(nextIndex))) {
            triggerStrike();
            return ActionResult.STRIKE;
        }
        pressed[position] = true;
        nextIndex++;
        if (nextIndex == SYMBOLS_PER_PUZZLE) {
            markSolved();
            return ActionResult.SOLVED;
        }
        return ActionResult.PROGRESS;
    }

    public List<SymbolId> getDisplayedSymbols() { return List.copyOf(displayedSymbols); }
    public List<SymbolId> getCorrectOrder() { return List.copyOf(correctOrder); }
    public boolean isPressed(int position) { return position >= 0 && position < pressed.length && pressed[position]; }
}
