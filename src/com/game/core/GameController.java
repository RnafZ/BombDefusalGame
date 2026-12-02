package com.game.core;

import com.game.modules.GameModule;
import com.game.modules.ModuleFactory;

import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * Pengatur satu sesi permainan: membuat bomb, memilih modul, menjalankan timer,
 * dan menentukan menang atau kalah. UI hanya berkomunikasi lewat class ini.
 */
public class GameController {
    private final Random random = new Random();

    private Bomb bomb;
    private GameSession currentSession;
    private TimeController timeController;

    private IntConsumer onTickCallback;
    private IntConsumer onStrikeCallback;
    private Runnable onModuleSolvedCallback;
    private Consumer<GameSession> onGameEndedCallback;

    /**
     * Menyiapkan sesi baru. Urutannya penting: bomb dibuat dulu, baru modul dibuat dengan bomb tersebut.
     * Memilih empat modul terjadi di sini, sekali per sesi. Timer baru berjalan setelah {@link #startTimer()}.
     */
    public void startGame() {
        stopCurrentGame();

        Bomb newBomb = new Bomb(random);
        List<GameModule> modules =
                ModuleFactory.createRandomModules(newBomb, GameSession.MODULE_COUNT, random);

        TimeController newTimer = new TimeController(GameSession.TIMER_SECOND);
        this.bomb = newBomb;
        this.timeController = newTimer;
        newBomb.setTimeProvider(newTimer::getRemainingSeconds);
        this.currentSession = new GameSession(modules.stream().map(GameModule::getModuleName).toList());

        for (GameModule module : modules) {
            newBomb.addModule(module);
            module.generatePuzzle();
            module.setOnSolvedCallback(this::handleModuleSolved);
        }

        newBomb.setOnStrikeCallback(this::handleStrike);
        newBomb.setOnBombExplodedCallback(() -> endGameLose(GameSession.EndCause.STRIKES));

        newTimer.setOnTickCallback(seconds -> {
            if (onTickCallback != null) {
                onTickCallback.accept(seconds);
            }
        });
        newTimer.setOnTimeUpCallback(() -> endGameLose(GameSession.EndCause.TIME_UP));
    }

    /**
     * Menjalankan countdown sesi saat ini. Dipisahkan dari {@link #startGame()} agar UI dapat memanggilnya
     * setelah panel selesai dibuat; jika tidak, waktu pemain terpotong oleh proses pemuatan gambar.
     * Aman dipanggil berulang kali.
     */
    public void startTimer() {
        if (timeController != null && bomb.isActive() && !currentSession.isGameOver()) {
            timeController.start();
        }
    }

    /** Dipanggil Bomb setiap strike bertambah: mempercepat timer lalu memberi tahu UI. */
    private void handleStrike(int strikes) {
        if (strikes < Bomb.MAX_STRIKES) {
            timeController.setStrikeCount(strikes);
        }
        if (onStrikeCallback != null) {
            onStrikeCallback.accept(strikes);
        }
    }

    /** Dipanggil modul saat selesai: memberi tahu UI lebih dulu, lalu memeriksa kemenangan. */
    private void handleModuleSolved() {
        if (onModuleSolvedCallback != null) {
            onModuleSolvedCallback.run();
        }
        checkWinCondition();
    }

    private void checkWinCondition() {
        if (currentSession == null || currentSession.isGameOver() || !bomb.areAllModulesSolved()) {
            return;
        }
        timeController.stop();
        bomb.deactivate();
        currentSession.finishWin(
                timeController.getRemainingSeconds(), bomb.getStrikes(), bomb.getSolvedModuleCount());
        finishSession();
    }

    private void endGameLose(GameSession.EndCause cause) {
        if (currentSession == null || currentSession.isGameOver()) {
            return;
        }
        timeController.stop();
        bomb.deactivate();
        currentSession.finishLose(
                timeController.getRemainingSeconds(), bomb.getStrikes(), bomb.getSolvedModuleCount(), cause);
        finishSession();
    }

    /** Membersihkan modul lalu memberi tahu UI bahwa permainan selesai (hanya sekali per sesi). */
    private void finishSession() {
        bomb.getModules().forEach(GameModule::dispose);
        if (onGameEndedCallback != null) {
            onGameEndedCallback.accept(currentSession);
        }
    }

    /** Menghentikan sesi yang sedang berjalan tanpa menyatakan menang atau kalah. */
    public void stopCurrentGame() {
        if (timeController != null) {
            timeController.stop();
        }
        if (bomb != null) {
            bomb.deactivate();
            bomb.getModules().forEach(GameModule::dispose);
        }
    }

    public Bomb getCurrentBomb() { return bomb; }
    public GameSession getCurrentSession() { return currentSession; }
    public TimeController getTimerController() { return timeController; }

    public void setOnTickCallback(IntConsumer callback) { this.onTickCallback = callback; }
    public void setOnStrikeCallback(IntConsumer callback) { this.onStrikeCallback = callback; }
    public void setOnModuleSolvedCallback(Runnable callback) { this.onModuleSolvedCallback = callback; }
    public void setOnGameEndedCallback(Consumer<GameSession> callback) { this.onGameEndedCallback = callback; }
}
