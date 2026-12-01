package com.game.modules;

import com.game.core.Bomb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class MorseModule extends AbstractModule {

    public record Pulse(boolean on, int units) {}

    private static final Map<String, String> WORD_FREQUENCIES;
    private static final List<String> FREQUENCIES;
    private static final Map<Character, String> MORSE_CODE;

    static {
        Map<String, String> wf = new LinkedHashMap<>();
        wf.put("shell",  "3.505 MHz");
        wf.put("halls",  "3.515 MHz");
        wf.put("slick",  "3.522 MHz");
        wf.put("trick",  "3.532 MHz");
        wf.put("boxes",  "3.535 MHz");
        wf.put("leaks",  "3.542 MHz");
        wf.put("strobe", "3.545 MHz");
        wf.put("bistro", "3.552 MHz");
        wf.put("flick",  "3.555 MHz");
        wf.put("bombs",  "3.565 MHz");
        wf.put("break",  "3.572 MHz");
        wf.put("brick",  "3.575 MHz");
        wf.put("steak",  "3.582 MHz");
        wf.put("sting",  "3.592 MHz");
        wf.put("vector", "3.595 MHz");
        wf.put("beats",  "3.600 MHz");
        WORD_FREQUENCIES = Collections.unmodifiableMap(wf);
        FREQUENCIES = List.copyOf(wf.values());

        Map<Character, String> mc = new LinkedHashMap<>();
        mc.put('a', ".-");    mc.put('b', "-...");  mc.put('c', "-.-.");  mc.put('d', "-..");
        mc.put('e', ".");     mc.put('f', "..-.");  mc.put('g', "--.");   mc.put('h', "....");
        mc.put('i', "..");    mc.put('j', ".---");  mc.put('k', "-.-");   mc.put('l', ".-..");
        mc.put('m', "--");    mc.put('n', "-.");    mc.put('o', "---");   mc.put('p', ".--.");
        mc.put('q', "--.-");  mc.put('r', ".-.");   mc.put('s', "...");   mc.put('t', "-");
        mc.put('u', "..-");   mc.put('v', "...-");  mc.put('w', ".--");   mc.put('x', "-..-");
        mc.put('y', "-.--");  mc.put('z', "--..");
        MORSE_CODE = Collections.unmodifiableMap(mc);
    }

    private String targetWord;
    private String targetFrequency;
    private int selectedFrequencyIndex;

    public MorseModule(Bomb bomb) {
        super(bomb);
        generatePuzzle();
    }

    public MorseModule(Bomb bomb, String fixedWord) {
        super(bomb);
        if (fixedWord == null) {
            throw new IllegalArgumentException("Kata tidak boleh null");
        }
        String normalized = fixedWord.trim().toLowerCase();
        if (!WORD_FREQUENCIES.containsKey(normalized)) {
            throw new IllegalArgumentException("Kata tidak ada di manual: " + fixedWord);
        }
        this.targetWord = normalized;
        this.targetFrequency = WORD_FREQUENCIES.get(normalized);
        reset();
    }

    @Override
    public String getModuleId() {
        return "morse";
    }

    @Override
    public String getModuleName() {
        return "Morse Code";
    }

    @Override
    public void generatePuzzle() {
        List<String> words = new ArrayList<>(WORD_FREQUENCIES.keySet());
        this.targetWord = words.get(new Random().nextInt(words.size()));
        this.targetFrequency = WORD_FREQUENCIES.get(this.targetWord);
        reset();
    }

    public void reset() {
        this.solved = false;
        this.selectedFrequencyIndex = 0;
    }

    public String getTargetWord() {
        return targetWord;
    }

    public String getTargetFrequency() {
        return targetFrequency;
    }

    public static List<String> getAllFrequencies() {
        return FREQUENCIES;
    }

    public static Map<String, String> getWordFrequencyTable() {
        return WORD_FREQUENCIES;
    }

    public String getSelectedFrequency() {
        return FREQUENCIES.get(selectedFrequencyIndex);
    }

    public int getSelectedFrequencyIndex() {
        return selectedFrequencyIndex;
    }

    public void nextFrequency() {
        if (!isSolved() && selectedFrequencyIndex < FREQUENCIES.size() - 1) {
            selectedFrequencyIndex++;
        }
    }

    public void previousFrequency() {
        if (!isSolved() && selectedFrequencyIndex > 0) {
            selectedFrequencyIndex--;
        }
    }

    public boolean transmitSelectedFrequency() {
        return submitFrequency(getSelectedFrequency());
    }

    public boolean submitFrequency(String frequency) {
        if (isSolved()) {
            return true;
        }
        if (frequency != null && frequency.trim().equalsIgnoreCase(targetFrequency)) {
            this.solved = true;
            return true;
        } else {
            triggerStrike();
            return false;
        }
    }

    public String getTargetMorseCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < targetWord.length(); i++) {
            String code = MORSE_CODE.get(targetWord.charAt(i));
            if (code != null) {
                if (i > 0) {
                    sb.append(" ");
                }
                sb.append(code);
            }
        }
        return sb.toString();
    }

    public List<Pulse> getMorsePulses() {
        List<Pulse> pulses = new ArrayList<>();

        for (int i = 0; i < targetWord.length(); i++) {
            String code = MORSE_CODE.get(targetWord.charAt(i));
            if (code == null) {
                continue;
            }

            for (int j = 0; j < code.length(); j++) {
                char symbol = code.charAt(j);
                pulses.add(new Pulse(true, symbol == '-' ? 3 : 1));

                if (j < code.length() - 1) {
                    pulses.add(new Pulse(false, 1));
                }
            }

            if (i < targetWord.length() - 1) {
                pulses.add(new Pulse(false, 3));
            } else {
                pulses.add(new Pulse(false, 7));
            }
        }

        return Collections.unmodifiableList(pulses);
    }
}