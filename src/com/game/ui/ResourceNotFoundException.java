package com.game.ui;

/** Dilempar ketika gambar atau stylesheet di classpath tidak ditemukan atau gagal dibaca. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String path) {
        super("Resource tidak ditemukan: " + path);
    }

    public ResourceNotFoundException(String path, Throwable cause) {
        super("Resource gagal dimuat: " + path, cause);
    }
}
