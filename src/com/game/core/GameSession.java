package com.game.core;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Catatan satu sesi permainan: status, penyebab berakhir, waktu tersisa, strike, dan modul yang selesai.
 * Objek ini menjadi sumber data untuk Result Screen dan riwayat permainan.
 */
public class GameSession {
    public enum GameState {
        PLAYING, WIN, LOSE
    }

    /** Penyebab permainan berakhir, lengkap dengan teks yang ditampilkan pada Result Screen. */
    public enum EndCause {
        NONE("", "", ""),
        DEFUSED("BOMB DEFUSED", "DEFUSED", "Bom berhasil dijinakkan!"),
        STRIKES("BOMB EXPLODED", "EXPLODED", "Bom meledak karena mencapai 3 strike."),
        TIME_UP("TIME'S UP", "TIME UP", "Waktu habis sebelum bom dijinakkan.");

        private final String title;
        private final String shortLabel;
        private final String description;

        EndCause(String title, String shortLabel, String description) {
            this.title = title;
            this.shortLabel = shortLabel;
            this.description = description;
        }

        /** Judul besar pada Result Screen. */
        public String getTitle() { return title; }

        /** Label singkat untuk baris riwayat. */
        public String getShortLabel() { return shortLabel; }

        public String getDescription() { return description; }
    }

    public static final int MODULE_COUNT = 4;
    public static final int TIMER_SECOND = 420;

    private final LocalDateTime startedAt = LocalDateTime.now();
    private final List<String> moduleNames;

    private GameState state = GameState.PLAYING;
    private EndCause endCause = EndCause.NONE;
    private int finalTimeRemaining = TIMER_SECOND;
    private int finalStrikes;
    private int solvedModules;

    public GameSession(List<String> moduleNames) {
        this.moduleNames = new ArrayList<>(moduleNames);
    }

    public void finishWin(int timeRemaining, int strikes, int solvedModules) {
        if (state == GameState.PLAYING) {
            state = GameState.WIN;
            storeResult(timeRemaining, strikes, solvedModules, EndCause.DEFUSED);
        }
    }

    public void finishLose(int timeRemaining, int strikes, int solvedModules, EndCause cause) {
        if (cause == EndCause.NONE || cause == EndCause.DEFUSED) {
            throw new IllegalArgumentException("Penyebab kekalahan tidak valid: " + cause);
        }
        if (state == GameState.PLAYING) {
            state = GameState.LOSE;
            storeResult(timeRemaining, strikes, solvedModules, cause);
        }
    }

    private void storeResult(int timeRemaining, int strikes, int solved, EndCause cause) {
        this.finalTimeRemaining = Math.max(0, timeRemaining);
        this.finalStrikes = strikes;
        this.solvedModules = solved;
        this.endCause = cause;
    }

    public int getModuleCount() { return MODULE_COUNT; }
    public int getInitialDurationSeconds() { return TIMER_SECOND; }
    public GameState getState() { return state; }
    public boolean isWin() { return state == GameState.WIN; }
    public int getFinalTimeRemaining() { return finalTimeRemaining; }
    public int getFinalStrikes() { return finalStrikes; }
    public int getSolvedModules() { return solvedModules; }
    public EndCause getEndCause() { return endCause; }
    public String getEndReason() { return endCause.getDescription(); }
    public LocalDateTime getStartedAt() { return startedAt; }
    public List<String> getModuleNames() { return Collections.unmodifiableList(moduleNames); }

    public boolean isGameOver() {
        return state != GameState.PLAYING;
    }
}
