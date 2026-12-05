package com.game.modules;

import com.game.core.Bomb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Factory yang memilih dan membuat modul untuk satu sesi permainan.
 * Pemilihan acak hanya terjadi di sini, satu kali per sesi baru.
 */
public final class ModuleFactory {

    private ModuleFactory() {
    }

    /**
     * Memilih {@code count} jenis modul yang berbeda secara acak dari enam jenis.
     * Hasilnya sudah terurut acak, sehingga posisi slot panel juga acak.
     */
    public static List<ModuleType> pickRandomTypes(int count, Random random) {
        List<ModuleType> pool = new ArrayList<>(List.of(ModuleType.values()));
        if (count < 1 || count > pool.size()) {
            throw new IllegalArgumentException(
                    "Jumlah modul harus 1.." + pool.size() + ", diterima: " + count);
        }
        Collections.shuffle(pool, random);
        return new ArrayList<>(pool.subList(0, count));
    }

    /** Membuat satu modul sesuai jenisnya, terhubung ke bomb yang diberikan. */
    public static GameModule create(ModuleType type, Bomb bomb, Random random) {
        return switch (type) {
            case WIRES -> new WireModule(bomb, random);
            case BUTTON -> new ButtonModule(bomb, random);
            case SIMON_SAYS -> new SimonSaysModule(bomb, random);
            case MORSE -> new MorseModule(bomb, random);
            case SYMBOLS -> new SymbolsModule(bomb, random);
            case MEMORY -> new MemoryModule(bomb, random);
        };
    }

    /** Memilih jenis modul secara acak lalu membuat modulnya. */
    public static List<GameModule> createRandomModules(Bomb bomb, int count, Random random) {
        List<GameModule> modules = new ArrayList<>();
        for (ModuleType type : pickRandomTypes(count, random)) {
            modules.add(create(type, bomb, random));
        }
        return modules;
    }
}
