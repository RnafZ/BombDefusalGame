package com.game.ui.modules;

import com.game.modules.ButtonModule;
import com.game.modules.GameModule;
import com.game.modules.MemoryModule;
import com.game.modules.MorseModule;
import com.game.modules.SimonSaysModule;
import com.game.modules.SymbolsModule;
import com.game.modules.WireModule;
import javafx.geometry.Rectangle2D;

/** Membuat tampilan yang sesuai untuk setiap jenis modul. */
public final class ModuleViewFactory {

    private ModuleViewFactory() {
    }

    public static ModuleView create(GameModule module, Rectangle2D slot) {
        return switch (module.getType()) {
            case WIRES -> new WireModuleView((WireModule) module, slot);
            case BUTTON -> new ButtonModuleView((ButtonModule) module, slot);
            case SIMON_SAYS -> new SimonSaysModuleView((SimonSaysModule) module, slot);
            case MORSE -> new MorseModuleView((MorseModule) module, slot);
            case SYMBOLS -> new SymbolsModuleView((SymbolsModule) module, slot);
            case MEMORY -> new MemoryModuleView((MemoryModule) module, slot);
        };
    }
}
