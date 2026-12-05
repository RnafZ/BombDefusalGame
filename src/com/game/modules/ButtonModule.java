package com.game.modules;

import com.game.core.Bomb;
import com.game.core.TimeController;

import java.util.Random;
import java.util.function.LongSupplier;

/**
 * Modul The Button (manual 2.2). Warna dan label tombol menentukan aksi yang benar:
 * tahan, tekan-lepas cepat, atau tekan-lepas cepat dua kali. Jika harus ditahan,
 * warna lampu strip menentukan digit timer saat tombol dilepas.
 */
public class ButtonModule extends AbstractModule {

    public enum ButtonColor { RED, BLUE, YELLOW, WHITE }

    public enum ButtonLabel {
        ABORT("ABORT"), DETONATE("DETONATE"), HOLD("HOLD"), DONT("DON\u2019T");

        private final String text;

        ButtonLabel(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }

    /** Warna lampu strip beserta digit timer yang membuat tombol boleh dilepas. */
    public enum StripColor {
        BLUE(4), RED(1), YELLOW(5), GREEN(3);

        private final int releaseDigit;

        StripColor(int releaseDigit) {
            this.releaseDigit = releaseDigit;
        }

        public int getReleaseDigit() {
            return releaseDigit;
        }
    }

    public enum ButtonAction { HOLD, TAP, DOUBLE_TAP }

    /** Tekan-lepas yang durasinya tidak lebih dari ini dianggap "cepat". */
    static final long TAP_MAX_MILLIS = 500;
    /** Jarak maksimum antara dua ketukan agar dihitung sebagai ketukan ganda. */
    static final long DOUBLE_TAP_MAX_GAP_MILLIS = 800;

    private final Random random;
    private LongSupplier clock = System::currentTimeMillis;

    private ButtonColor color;
    private ButtonLabel label;
    private StripColor stripColor;
    private ButtonAction requiredAction;

    private long pressStartMillis = -1;
    private long firstTapReleaseMillis = -1;

    public ButtonModule(Bomb bomb, Random random) {
        super(bomb, ModuleType.BUTTON);
        this.random = random;
    }

    @Override
    public void generatePuzzle() {
        color = ButtonColor.values()[random.nextInt(ButtonColor.values().length)];
        label = ButtonLabel.values()[random.nextInt(ButtonLabel.values().length)];
        stripColor = StripColor.values()[random.nextInt(StripColor.values().length)];
        requiredAction = determineAction(color, label, getBomb().isIndicatorLit("CAR"));
        pressStartMillis = -1;
        firstTapReleaseMillis = -1;
    }

    /**
     * Aturan manual 2.2, dicek berurutan; aturan pertama yang cocok dipakai.
     * Aturan 4 ("Don't") dibaca sebagai: label tombol bertuliskan Don't.
     */
    static ButtonAction determineAction(ButtonColor color, ButtonLabel label, boolean carIndicatorLit) {
        if (color == ButtonColor.BLUE && label == ButtonLabel.ABORT) {
            return ButtonAction.HOLD;
        }
        if (label == ButtonLabel.DETONATE) {
            return ButtonAction.DOUBLE_TAP;
        }
        if (color == ButtonColor.WHITE && carIndicatorLit) {
            return ButtonAction.HOLD;
        }
        if (label == ButtonLabel.DONT) {
            return ButtonAction.HOLD;
        }
        if (color == ButtonColor.YELLOW) {
            return ButtonAction.HOLD;
        }
        if (color == ButtonColor.RED && label == ButtonLabel.HOLD) {
            return ButtonAction.TAP;
        }
        return ButtonAction.HOLD;
    }

    /** Pemain menekan tombol. Penilaian baru dilakukan saat tombol dilepas. */
    public void press() {
        if (isInteractive() && pressStartMillis < 0) {
            pressStartMillis = clock.getAsLong();
        }
    }

    /** Pemain melepas tombol; durasi tekan dan digit timer dinilai di sini. */
    public ActionResult release() {
        if (pressStartMillis < 0) {
            return ActionResult.IGNORED;
        }
        long now = clock.getAsLong();
        boolean quick = now - pressStartMillis <= TAP_MAX_MILLIS;
        pressStartMillis = -1;
        if (!isInteractive()) {
            return ActionResult.IGNORED;
        }

        switch (requiredAction) {
            case HOLD:
                if (!quick && timerContainsDigit(stripColor.getReleaseDigit())) {
                    return solve();
                }
                return fail();
            case TAP:
                return quick ? solve() : fail();
            default: // DOUBLE_TAP
                if (!quick) {
                    firstTapReleaseMillis = -1;
                    return fail();
                }
                if (firstTapReleaseMillis >= 0 && now - firstTapReleaseMillis <= DOUBLE_TAP_MAX_GAP_MILLIS) {
                    return solve();
                }
                firstTapReleaseMillis = now;
                return ActionResult.PROGRESS;
        }
    }

    private boolean timerContainsDigit(int digit) {
        String shownTime = TimeController.formatTime(getBomb().getRemainingSeconds());
        return shownTime.indexOf(Character.forDigit(digit, 10)) >= 0;
    }

    private ActionResult solve() {
        markSolved();
        return ActionResult.SOLVED;
    }

    private ActionResult fail() {
        firstTapReleaseMillis = -1;
        triggerStrike();
        return ActionResult.STRIKE;
    }

    /** Hanya untuk pengujian: mengganti sumber waktu agar durasi tekan dapat disimulasikan. */
    void setClock(LongSupplier clock) {
        this.clock = clock;
    }

    public ButtonColor getButtonColor() { return color; }
    public ButtonLabel getLabel() { return label; }
    public StripColor getStripColor() { return stripColor; }
    public ButtonAction getRequiredAction() { return requiredAction; }
}
