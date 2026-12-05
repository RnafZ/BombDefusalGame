
package com.game.modules;

public interface GameModule {

    String getModuleId();
    String getModuleName();
    boolean isSolved();

    void generatePuzzle();
    void resetModule();

    void setOnSolvedCallback(Runnable onSolved);
    void setOnStrikeCallback(Runnable onStrike);

    // Membersihkan resource ketika modul tidak digunakan lagi
    default void dispose() {
        // Default: tidak ada resource yang perlu dibersihkan
    }
}
