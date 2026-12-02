package com.game.modules;

import com.game.core.Bomb;
import java.util.*;

public class SymbolModule extends AbstractModule {
    private static final List<List<String>> COLUMNS = List.of(
        List.of("BALLOON", "AT", "LAMBDA", "LIGHTNING", "SQUID", "H_HOOK", "BACKWARD_C"),
        List.of("EURO", "BALLOON", "BACKWARD_C", "SWIRL", "WHITE_STAR", "H_HOOK", "QUESTION"),
        List.of("COPYRIGHT", "BUTT", "SWIRL", "DOUBLE_K", "HALF_3", "LAMBDA", "WHITE_STAR"),
        List.of("SIX", "PARAGRAPH", "BT", "SQUID", "DOUBLE_K", "QUESTION", "SMILEY"),
        List.of("TRIDENT", "SMILEY", "BT", "C_DOT", "PARAGRAPH", "DRAGON", "BLACK_STAR"),
        List.of("SIX", "EURO", "TRACKS", "AE", "TRIDENT", "N_HAT", "OMEGA")
    );

    private List<String> displayedSymbols; // 4 simbol yang ditampilkan acak pada tombol UI
    private List<String> correctOrder;     // Urutan 4 simbol yang wajib ditekan (atas ke bawah)
    private boolean[] pressedStatus;
    private int currentStep;

    public SymbolModule(Bomb bomb) {
        super(bomb);
        generatePuzzle();
    }

    @Override
    public String getModuleId() {
        return "SYMBOL";
    }

    @Override
    public String getModuleName() {
        return "On the Subject of Symbol";
    }

    @Override
    public void generatePuzzle() {
        Random rand = new Random();

        // 1. Pilih 1 kolom acak dari 6 kolom
        List<String> selectedColumn = COLUMNS.get(rand.nextInt(COLUMNS.size()));

        // 2. Ambil 4 simbol unik secara acak dari kolom terpilih
        List<String> pool = new ArrayList<>(selectedColumn);
        Collections.shuffle(pool);
        List<String> chosenFour = pool.subList(0, 4);

        // 3. Tentukan urutan tekan yang benar sesuai posisi atas-ke-bawah pada kolom asli
        correctOrder = new ArrayList<>();
        for (String sym : selectedColumn) {
            if (chosenFour.contains(sym)) {
                correctOrder.add(sym);
            }
        }

        // 4. Acak posisi tampilannya untuk 4 tombol keypad di UI
        displayedSymbols = new ArrayList<>(chosenFour);
        Collections.shuffle(displayedSymbols);

        pressedStatus = new boolean[4];
        currentStep = 0;
    }

    // Dipanggil oleh UI JavaFX saat pemain menekan tombol keypad ke-buttonIndex (0..3)
    public boolean pressButton(int buttonIndex) {
        if (solved || buttonIndex < 0 || buttonIndex >= 4 || pressedStatus[buttonIndex]) {
            return false;
        }

        String clickedSymbol = displayedSymbols.get(buttonIndex);
        String expectedSymbol = correctOrder.get(currentStep);

        if (clickedSymbol.equals(expectedSymbol)) {
            pressedStatus[buttonIndex] = true;
            currentStep++;
            if (currentStep == 4) {
                markSolved(); // Keempat simbol ditekan dengan urutan yang benar!
            }
            return true;
        } else {
            triggerStrike(); // Salah urutan -> tambah strike pada bom!
            return false;
        }
    }

    // --- GETTERS UNTUK UI JAVAFX (MEMBER 2) ---
    public List<String> getDisplayedSymbols() {
        return Collections.unmodifiableList(displayedSymbols);
    }

    public boolean isButtonPressed(int index) {
        return pressedStatus[index];
    }
}
