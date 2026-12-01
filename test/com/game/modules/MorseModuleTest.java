package com.game.modules;

import com.game.core.Bomb;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MorseModuleTest {

    private Bomb bomb;

    @BeforeEach
    void setUp() {
        bomb = new Bomb();
    }

    @Test
    void testFixedWordValid() {
        MorseModule module = new MorseModule(bomb, "shell");

        assertEquals("shell", module.getTargetWord());
        assertEquals("3.505 MHz", module.getTargetFrequency());
        assertEquals("morse", module.getModuleId());
        assertEquals("Morse Code", module.getModuleName());
        assertFalse(module.isSolved());
    }

    @Test
    void testFixedWordInvalidThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new MorseModule(bomb, "kata_ngasal"));
        assertThrows(IllegalArgumentException.class, () -> new MorseModule(bomb, null));
    }

    @Test
    void testFrequencyNavigation() {
        MorseModule module = new MorseModule(bomb, "halls");

        assertEquals("3.505 MHz", module.getSelectedFrequency());

        module.previousFrequency();
        assertEquals("3.505 MHz", module.getSelectedFrequency());

        module.nextFrequency();
        assertEquals("3.515 MHz", module.getSelectedFrequency());

        module.previousFrequency();
        assertEquals("3.505 MHz", module.getSelectedFrequency());
    }

    @Test
    void testSubmitWrongAndCorrectFrequency() {
        MorseModule module = new MorseModule(bomb, "halls");

        assertFalse(module.transmitSelectedFrequency());
        assertFalse(module.isSolved());

        module.nextFrequency();
        assertTrue(module.transmitSelectedFrequency());
        assertTrue(module.isSolved());
    }

    @Test
    void testNavigationLockedAfterSolved() {
        MorseModule module = new MorseModule(bomb, "shell"); 
        assertTrue(module.transmitSelectedFrequency());

        module.nextFrequency();
        assertEquals("3.505 MHz", module.getSelectedFrequency());
    }

    @Test
    void testMorseCodeTranslation() {
        MorseModule module = new MorseModule(bomb, "shell");
        assertEquals("... .... . .-.. .-..", module.getTargetMorseCode());
    }

    @Test
    void testMorsePulses() {
        MorseModule module = new MorseModule(bomb, "shell");
        List<MorseModule.Pulse> pulses = module.getMorsePulses();

        assertFalse(pulses.isEmpty());

        MorseModule.Pulse first = pulses.get(0);
        assertTrue(first.on());
        assertEquals(1, first.units());

        MorseModule.Pulse last = pulses.get(pulses.size() - 1);
        assertFalse(last.on());
        assertEquals(7, last.units());
    }

    @Test
    void testGeneratePuzzle() {
        MorseModule module = new MorseModule(bomb);
        module.generatePuzzle();

        assertTrue(MorseModule.getWordFrequencyTable().containsKey(module.getTargetWord()));
        assertFalse(module.isSolved());
    }
}