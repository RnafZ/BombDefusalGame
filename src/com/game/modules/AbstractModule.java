package com.game.modules;

import com.game.core.Bomb;

/**
 * Kerangka dasar semua modul: menyimpan status solved, callback, dan referensi ke bomb.
 * Subclass cukup mengimplementasikan {@link #generatePuzzle()} dan memanggil
 * {@link #markSolved()} atau {@link #triggerStrike()} dari logika puzzle masing-masing.
 */
public abstract class AbstractModule implements GameModule {
    private final Bomb bomb;
    private final ModuleType type;
    private boolean solved;
    private Runnable onSolvedCallback;
    private Runnable onStrikeCallback;

    protected AbstractModule(Bomb bomb, ModuleType type) {
        this.bomb = bomb;
        this.type = type;
    }

    @Override
    public String getModuleId() {
        return type.getId();
    }

    @Override
    public String getModuleName() {
        return type.getDisplayName();
    }

    @Override
    public ModuleType getType() {
        return type;
    }

    @Override
    public boolean isSolved() {
        return solved;
    }

    /** Subclass memakai ini untuk membaca serial number, jumlah strike, indikator, dan lainnya. */
    protected Bomb getBomb() {
        return bomb;
    }

    /**
     * True jika pemain masih boleh berinteraksi: permainan berjalan dan modul belum solved.
     * UI dan logika puzzle memeriksa ini sebelum memproses klik.
     */
    public boolean isInteractive() {
        return bomb.isActive() && !solved;
    }

    /** Menandai modul selesai satu kali saja; panggilan berikutnya diabaikan. */
    protected void markSolved() {
        if (!isInteractive()) {
            return;
        }
        solved = true;
        if (onSolvedCallback != null) {
            onSolvedCallback.run();
        }
    }

    /** Menambah strike pada bomb lalu memberi tahu UI modul agar dapat memberi efek visual. */
    protected void triggerStrike() {
        if (!isInteractive()) {
            return;
        }
        bomb.addStrike();
        if (onStrikeCallback != null) {
            onStrikeCallback.run();
        }
    }

    @Override
    public void resetModule() {
        solved = false;
        generatePuzzle();
    }

    @Override
    public void dispose() {
        onSolvedCallback = null;
        onStrikeCallback = null;
    }

    @Override
    public void setOnSolvedCallback(Runnable onSolved) {
        this.onSolvedCallback = onSolved;
    }

    @Override
    public void setOnStrikeCallback(Runnable onStrike) {
        this.onStrikeCallback = onStrike;
    }
}
