package com.game.modules;

/** Hasil satu aksi pemain pada modul; dipakai UI untuk memperbarui tampilan. */
public enum ActionResult {
    /** Aksi tidak diproses (modul sudah solved, game selesai, atau input tidak valid). */
    IGNORED,
    /** Aksi benar tetapi modul belum selesai. */
    PROGRESS,
    /** Aksi salah; strike sudah ditambahkan ke bomb. */
    STRIKE,
    /** Aksi benar dan modul selesai. */
    SOLVED
}
