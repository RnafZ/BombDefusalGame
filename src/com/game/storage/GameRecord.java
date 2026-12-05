package com.game.storage;

import com.game.core.GameSession;
import com.game.core.GameSession.EndCause;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Satu baris riwayat permainan. Hanya berisi data yang disimpan ke file,
 * sehingga tidak bergantung pada objek permainan yang sedang berjalan.
 */
public record GameRecord(
        LocalDateTime playedAt,
        EndCause endCause,
        int timeRemainingSeconds,
        int strikes,
        int solvedModules,
        int totalModules,
        List<String> moduleNames) {

    public GameRecord {
        moduleNames = List.copyOf(moduleNames);
    }

    /** Mengambil hasil akhir dari sesi yang sudah selesai. */
    public static GameRecord fromSession(GameSession session) {
        return new GameRecord(
                session.getStartedAt(),
                session.getEndCause(),
                session.getFinalTimeRemaining(),
                session.getFinalStrikes(),
                session.getSolvedModules(),
                session.getModuleCount(),
                session.getModuleNames());
    }

    public boolean isWin() {
        return endCause == EndCause.DEFUSED;
    }
}
