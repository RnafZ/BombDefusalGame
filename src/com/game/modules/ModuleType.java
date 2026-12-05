package com.game.modules;

/**
 * Daftar enam jenis modul yang tersedia di game.
 * Setiap sesi hanya memakai empat jenis dari enam ini (lihat {@link ModuleFactory}).
 */
public enum ModuleType {
    WIRES("wires", "Wires"),
    BUTTON("button", "The Button"),
    SIMON_SAYS("simon_says", "Simon Says"),
    MORSE("morse", "Morse Code"),
    SYMBOLS("symbols", "Symbols"),
    MEMORY("memory", "Memory");

    private final String id;
    private final String displayName;

    ModuleType(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    /** Id singkat yang sama dengan nama folder aset modul, misalnya "simon_says". */
    public String getId() {
        return id;
    }

    /** Nama yang ditampilkan ke pemain, juga dipakai pada riwayat permainan. */
    public String getDisplayName() {
        return displayName;
    }
}
