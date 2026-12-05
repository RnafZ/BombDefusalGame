package com.game.storage;

import com.game.core.GameSession.EndCause;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Menyimpan dan membaca riwayat permainan dari file teks. Satu permainan = satu baris:
 *
 * <pre>waktu|penyebab|sisaDetik|strike|modulSelesai|totalModul|namaModul;namaModul;...</pre>
 *
 * Penerapan materi File I/O: {@link File} untuk lokasi dan pemeriksaan file, {@link FileWriter}
 * untuk menambah baris, dan {@link FileReader} untuk membaca kembali. Keduanya dibuka dengan
 * try-with-resources sehingga selalu tertutup walaupun terjadi kesalahan.
 */
public class GameHistoryRepository {
    public static final String DEFAULT_DIRECTORY = "data";
    public static final String DEFAULT_FILE_NAME = "history.txt";

    private static final String FIELD_SEPARATOR = "|";
    private static final String MODULE_SEPARATOR = ";";
    private static final int FIELD_COUNT = 7;

    private final File historyFile;

    /** Memakai data/history.txt relatif terhadap folder proyek (tempat game dijalankan). */
    public GameHistoryRepository() {
        this(new File(DEFAULT_DIRECTORY, DEFAULT_FILE_NAME));
    }

    public GameHistoryRepository(File historyFile) {
        this.historyFile = historyFile;
    }

    /** Menambahkan satu permainan di akhir file; folder dan file dibuat jika belum ada. */
    public void append(GameRecord record) throws IOException {
        File directory = historyFile.getParentFile();
        if (directory != null && !directory.exists() && !directory.mkdirs()) {
            throw new IOException("Folder riwayat tidak dapat dibuat: " + directory.getPath());
        }
        // Parameter true = mode append, sehingga riwayat lama tidak tertimpa.
        try (FileWriter writer = new FileWriter(historyFile, StandardCharsets.UTF_8, true)) {
            writer.write(serialize(record));
            writer.write(System.lineSeparator());
        }
    }

    /**
     * Membaca seluruh riwayat dari yang tertua ke yang terbaru.
     * File yang belum ada dianggap riwayat kosong. Baris yang rusak dilewati agar satu baris
     * yang salah tidak menghilangkan seluruh riwayat.
     */
    public List<GameRecord> readAll() throws IOException {
        List<GameRecord> records = new ArrayList<>();
        if (!historyFile.isFile()) {
            return records;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(historyFile, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    records.add(parse(line));
                } catch (IllegalArgumentException e) {
                    System.err.println("[Riwayat] Baris rusak dilewati: " + e.getMessage());
                }
            }
        }
        return records;
    }

    /** Menghapus seluruh riwayat dengan menghapus file-nya. */
    public void clear() throws IOException {
        if (historyFile.exists() && !historyFile.delete()) {
            throw new IOException("File riwayat tidak dapat dihapus: " + historyFile.getPath());
        }
    }

    public File getHistoryFile() {
        return historyFile;
    }

    // ---------- Format baris ----------

    static String serialize(GameRecord record) {
        List<String> names = record.moduleNames().stream().map(GameHistoryRepository::clean).toList();
        return String.join(FIELD_SEPARATOR,
                record.playedAt().toString(),
                record.endCause().name(),
                String.valueOf(record.timeRemainingSeconds()),
                String.valueOf(record.strikes()),
                String.valueOf(record.solvedModules()),
                String.valueOf(record.totalModules()),
                String.join(MODULE_SEPARATOR, names));
    }

    /** Mengubah satu baris menjadi {@link GameRecord}; melempar IllegalArgumentException bila formatnya salah. */
    static GameRecord parse(String line) {
        String[] fields = line.split("\\|", -1);
        if (fields.length != FIELD_COUNT) {
            throw new IllegalArgumentException("jumlah kolom salah (" + fields.length + "): " + line);
        }
        try {
            EndCause cause = EndCause.valueOf(fields[1]);
            if (cause == EndCause.NONE) {
                throw new IllegalArgumentException("penyebab kosong");
            }
            List<String> names = fields[6].isEmpty()
                    ? List.of() : Arrays.asList(fields[6].split(MODULE_SEPARATOR, -1));
            return new GameRecord(
                    LocalDateTime.parse(fields[0]),
                    cause,
                    Integer.parseInt(fields[2]),
                    Integer.parseInt(fields[3]),
                    Integer.parseInt(fields[4]),
                    Integer.parseInt(fields[5]),
                    names);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage() + " -> " + line, e);
        }
    }

    /** Membuang karakter pemisah dan baris baru dari teks bebas agar format baris tidak rusak. */
    private static String clean(String text) {
        return text.replace(FIELD_SEPARATOR, " ").replace(MODULE_SEPARATOR, " ").replaceAll("[\\r\\n]+", " ");
    }
}
