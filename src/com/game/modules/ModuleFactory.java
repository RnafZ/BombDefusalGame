package com.game.modules;

import com.game.core.Bomb;
import com.game.core.GameSession;
import java.util.*;
import java.util.function.Function;

public class ModuleFactory {
    public static List<GameModule> createGameModules(Bomb bomb) {
        List<Function<Bomb, GameModule>> availableCreators = new ArrayList<>();

        availableCreators.add(WireModule::new);
        availableCreators.add(SymbolModule::new);        
        List<GameModule> modules = new ArrayList<>();
        Random rand = new Random();

        if (availableCreators.size() >= GameSession.MODULE_COUNT) {
            Collections.shuffle(availableCreators);
            for (int i = 0; i < GameSession.MODULE_COUNT; i++) {
                modules.add(availableCreators.get(i).apply(bomb));
            }
        }
        else {
            for (int i = 0; i < GameSession.MODULE_COUNT; i++) {
                Function<Bomb, GameModule> creator = availableCreators.get(rand.nextInt(availableCreators.size()));
                modules.add(creator.apply(bomb));
            }
        }

        return modules;
    }
}
