package com.game.storage;

import java.util.List;

/** Ringkasan seluruh riwayat: jumlah main, menang, kalah, dan sisa waktu terbaik saat menang. */
public record HistoryStats(int totalGames, int wins, int losses, int bestRemainingSeconds) {

    /** Nilai bestRemainingSeconds bila belum pernah menang. */
    public static final int NO_BEST_TIME = -1;

    public static HistoryStats of(List<GameRecord> records) {
        int wins = 0;
        int best = NO_BEST_TIME;
        for (GameRecord record : records) {
            if (record.isWin()) {
                wins++;
                best = Math.max(best, record.timeRemainingSeconds());
            }
        }
        return new HistoryStats(records.size(), wins, records.size() - wins, best);
    }

    public boolean hasBestTime() {
        return bestRemainingSeconds != NO_BEST_TIME;
    }
}
