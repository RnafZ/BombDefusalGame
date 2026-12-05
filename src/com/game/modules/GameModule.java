package com.game.modules;

/**
 * Kontrak bersama untuk semua modul bom.
 * Controller dan Bomb hanya mengenal interface ini, sehingga enam jenis modul
 * dapat dikelola secara seragam (polymorphism).
 */
public interface GameModule {

    String getModuleId();
    String getModuleName();
    ModuleType getType();
    boolean isSolved();

    /** Membangkitkan puzzle acak. Dipanggil sekali oleh GameController sebelum UI dibuat. */
    void generatePuzzle();

    /** Mengembalikan modul ke kondisi belum selesai dengan puzzle baru. */
    void resetModule();

    /** Melepas callback dan menghentikan animasi modul. Aman dipanggil berkali-kali. */
    void dispose();

    void setOnSolvedCallback(Runnable onSolved);
    void setOnStrikeCallback(Runnable onStrike);
}
