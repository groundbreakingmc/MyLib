package com.github.groundbreakingmc.mylib.config;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads durations the way people write them: {@code 500ms}, {@code 1.5s}, {@code 1h30m} or
 * {@code 7d}. Russian units work too, such as {@code 1ч30м}.
 */
public final class Durations {

    private static final Pattern PART = Pattern.compile("(\\d+(?:\\.\\d+)?)(ms|мс|[wdhmsндчмс])");

    private Durations() {
    }

    /**
     * Reads a duration: one or more numbers, each with a unit. The units are {@code w}, {@code d},
     * {@code h}, {@code m}, {@code s} and {@code ms}, or {@code н}, {@code д}, {@code ч},
     * {@code м}, {@code с} and {@code мс}. Only {@code 0} needs no unit.
     *
     * @param text the duration, such as {@code 1h30m}
     * @return the duration to the millisecond, or {@code null} if the text is not one
     */
    public static @Nullable Duration parse(@NotNull String text) {
        final String written = text.strip().toLowerCase(Locale.ROOT);
        if (written.equals("0")) return Duration.ZERO;

        final Matcher part = PART.matcher(written);
        BigDecimal millis = BigDecimal.ZERO;
        int read = 0;
        // The next part has to start right where the last one ended.
        while (part.find() && part.start() == read) {
            final BigDecimal amount = new BigDecimal(part.group(1));
            millis = millis.add(amount.multiply(BigDecimal.valueOf(unitMillis(part.group(2)))));
            read = part.end();
        }
        if (read == 0 || read != written.length()) return null;
        try {
            return Duration.ofMillis(millis.setScale(0, RoundingMode.HALF_UP).longValueExact());
        } catch (final ArithmeticException e) {
            // Longer than a long can hold.
            return null;
        }
    }

    private static long unitMillis(String unit) {
        return switch (unit) {
            case "w", "н" -> 7 * 24 * 60 * 60 * 1_000L;
            case "d", "д" -> 24 * 60 * 60 * 1_000L;
            case "h", "ч" -> 60 * 60 * 1_000L;
            case "m", "м" -> 60 * 1_000L;
            case "s", "с" -> 1_000L;
            default -> 1L;
        };
    }
}
