
package com.game.modules;

import com.game.core.Bomb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;

public class ModuleFactory {

    public static List<GameModule> createRandomModules(
            Bomb bomb, int moduleCount, Random random) {

        Objects.requireNonNull(bomb, "Bomb tidak boleh null");
        Objects.requireNonNull(random, "Random tidak boleh null");

        if (moduleCount < 0) {
            throw new IllegalArgumentException(
                    "Jumlah modul tidak boleh negatif");
        }

        List<Function<Bomb, GameModule>> availableCreators =
                new ArrayList<>();

        // Daftar modul yang tersedia
        availableCreators.add(WireModule::new);
        availableCreators.add(SymbolModule::new);

        if (moduleCount > 0 && availableCreators.isEmpty()) {
            throw new IllegalStateException(
                    "Tidak ada modul yang tersedia");
        }

        List<GameModule> modules = new ArrayList<>();

        // Acak urutan daftar modul
        Collections.shuffle(availableCreators, random);

        // Jika jumlah modul yang diminta lebih banyak
        // daripada jenis modul yang tersedia,
        // modul dapat dipilih berulang kali.
        for (int i = 0; i < moduleCount; i++) {

            Function<Bomb, GameModule> creator;

            if (i < availableCreators.size()) {
                creator = availableCreators.get(i);
            } else {
                int randomIndex =
                        random.nextInt(availableCreators.size());

                creator = availableCreators.get(randomIndex);
            }

            modules.add(creator.apply(bomb));
        }

        return modules;
    }
}
