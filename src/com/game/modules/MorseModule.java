package com.game.modules;

import com.game.core.Bomb;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Modul Morse Code (manual 2.5). Lampu mengedipkan sebuah kata dalam kode Morse; pemain
 * menerjemahkannya, mencari frekuensi kata itu pada tabel manual, mengatur frekuensi, lalu menekan TX.
 */
public class MorseModule extends AbstractModule {

    /** Satu segmen sinyal: lampu menyala atau mati selama {@code units} satuan waktu. */
    public record Signal(boolean on, int units) {
    }

    // Tabel kata dan frekuensi dari manual, diurutkan menurut frekuensi.
    private static final String[] WORDS = {
            "shell", "halls", "slick", "trick", "boxes", "leaks",
            "flick", "bombs", "break", "brick", "steak", "sting"};
    private static final String[] FREQUENCIES = {
            "3.505", "3.515", "3.522", "3.532", "3.535", "3.542",
            "3.555", "3.565", "3.572", "3.575", "3.582", "3.592"};

    /** Kode Morse huruf A sampai Z (manual 2.5). */
    private static final String[] MORSE_CODES = {
            ".-", "-...", "-.-.", "-..", ".", "..-.", "--.", "....", "..", ".---", "-.-", ".-..", "--",
            "-.", "---", ".--.", "--.-", ".-.", "...", "-", "..-", "...-", ".--", "-..-", "-.--", "--.."};

    private final Random random;
    private int answerIndex;
    private int selectedIndex;

    public MorseModule(Bomb bomb, Random random) {
        super(bomb, ModuleType.MORSE);
        this.random = random;
    }

    @Override
    public void generatePuzzle() {
        answerIndex = random.nextInt(WORDS.length);
        // Frekuensi awal sengaja berbeda dari jawaban agar puzzle tidak selesai tanpa berpikir.
        selectedIndex = (answerIndex + 1 + random.nextInt(WORDS.length - 1)) % WORDS.length;
    }

    /** Menggeser frekuensi terpilih; melewati ujung daftar kembali ke sisi lainnya. */
    public void changeFrequency(int delta) {
        if (!isInteractive()) {
            return;
        }
        selectedIndex = Math.floorMod(selectedIndex + delta, FREQUENCIES.length);
    }

    /** Menekan TX: benar jika frekuensi terpilih adalah frekuensi kata yang dikedipkan. */
    public ActionResult transmit() {
        if (!isInteractive()) {
            return ActionResult.IGNORED;
        }
        if (selectedIndex == answerIndex) {
            markSolved();
            return ActionResult.SOLVED;
        }
        triggerStrike();
        return ActionResult.STRIKE;
    }

    /**
     * Mengubah sebuah kata menjadi urutan sinyal: titik = 1 satuan, garis = 3 satuan,
     * jeda antar simbol 1, jeda antar huruf 3, dan jeda 7 di akhir kata sebelum diulang.
     */
    public static List<Signal> buildSignals(String word) {
        List<Signal> signals = new ArrayList<>();
        for (int i = 0; i < word.length(); i++) {
            String code = MORSE_CODES[Character.toLowerCase(word.charAt(i)) - 'a'];
            for (int j = 0; j < code.length(); j++) {
                signals.add(new Signal(true, code.charAt(j) == '.' ? 1 : 3));
                if (j < code.length() - 1) {
                    signals.add(new Signal(false, 1));
                }
            }
            if (i < word.length() - 1) {
                signals.add(new Signal(false, 3));
            }
        }
        signals.add(new Signal(false, 7));
        return signals;
    }

    public List<Signal> getSignals() { return buildSignals(WORDS[answerIndex]); }
    public String getWord() { return WORDS[answerIndex]; }
    public String getAnswerFrequencyText() { return FREQUENCIES[answerIndex] + " MHz"; }
    public String getSelectedFrequencyText() { return FREQUENCIES[selectedIndex] + " MHz"; }
    public int getSelectedIndex() { return selectedIndex; }
    public int getFrequencyCount() { return FREQUENCIES.length; }
}
