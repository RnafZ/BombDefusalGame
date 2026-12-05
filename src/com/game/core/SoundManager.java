package com.game.core;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class SoundManager {
    private static final String SOUND_PATH = "/com/game/sound/";
    private static final Map<String, AudioClip> sfxCache = new HashMap<>();
    /** SFX yang gagal dimuat; dicatat agar kegagalan tidak diulang dan log tidak dibanjiri setiap kali dipanggil. */
    private static final Set<String> failedSfx = new HashSet<>();
    private static MediaPlayer bgmPlayer;
    private static String currentBgm = "";

    private SoundManager() {}

    // --- BGM ---
    public static void playMenuBGM() {
        playBGM("bgm_menu.mp3", 0.4);
    }

    public static void playBGM(String fileName, double volume) {
        if (fileName.equals(currentBgm) && bgmPlayer != null) {
            return; 
        }
        stopBGM();

        URL resource = SoundManager.class.getResource(SOUND_PATH + fileName);
        if (resource == null) {
            System.err.println("File BGM tidak ditemukan: " + SOUND_PATH + fileName);
            return;
        }

        try {
            Media media = new Media(resource.toExternalForm());
            bgmPlayer = new MediaPlayer(media);
            bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            bgmPlayer.setVolume(volume);
            bgmPlayer.play();
            currentBgm = fileName;
        } catch (RuntimeException | LinkageError e) {
            // Format tidak didukung atau modul javafx.media tidak tersedia: game tetap berjalan tanpa BGM.
            System.err.println("BGM gagal dimuat: " + fileName + " (" + e + ")");
            bgmPlayer = null;
            currentBgm = "";
        }
    }

    public static void stopBGM() {
        if (bgmPlayer != null) {
            bgmPlayer.stop();
            bgmPlayer.dispose();
            bgmPlayer = null;
            currentBgm = "";
        }
    }

    // --- SFX (Efek Suara) ---
    public static void playSFX(String fileName) {
        if (failedSfx.contains(fileName)) {
            return;
        }
        AudioClip clip = sfxCache.get(fileName);
        if (clip == null) {
            clip = loadSfx(fileName);
            if (clip == null) {
                failedSfx.add(fileName);
                return;
            }
            sfxCache.put(fileName, clip);
        }
        try {
            clip.play();
        } catch (RuntimeException e) {
            System.err.println("SFX gagal diputar: " + fileName + " (" + e + ")");
        }
    }

    /** Memuat satu SFX; mengembalikan null (tanpa melempar) bila file tidak ada atau tidak dapat dibaca. */
    private static AudioClip loadSfx(String fileName) {
        URL resource = SoundManager.class.getResource(SOUND_PATH + fileName);
        if (resource == null) {
            System.err.println("File SFX tidak ditemukan: " + SOUND_PATH + fileName);
            return null;
        }
        try {
            return new AudioClip(resource.toExternalForm());
        } catch (RuntimeException | LinkageError e) {
            System.err.println("SFX gagal dimuat: " + fileName + " (" + e + ")");
            return null;
        }
    }

    // Shortcut sesuai nama file audio Anda
    public static void playCutWire()  { playSFX("cutwire.wav"); }
    public static void playPress()    { playSFX("press.wav"); }
    public static void playBeep()     { playSFX("beep.wav"); }
    public static void playStrike()   { playSFX("strike.wav"); }
    public static void playSolved()   { playSFX("solved.wav"); }
    public static void playDefuse()   { playSFX("defuse.wav"); }
    public static void playExplosion(){ playSFX("explosion.wav"); }
}