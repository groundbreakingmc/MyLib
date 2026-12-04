package com.github.groundbreakingmc.mylib.utils.time;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.StringJoiner;

/**
 * Writes intervals down with unit names from a config, such as {@code 1h 30m}.
 *
 * @param weeks   the name of weeks, such as {@code w}
 * @param days    the name of days
 * @param hours   the name of hours
 * @param minutes the name of minutes
 * @param seconds the name of seconds
 */
public record TimeFormatter(@NotNull String weeks, @NotNull String days, @NotNull String hours,
                            @NotNull String minutes, @NotNull String seconds) {

    /**
     * Writes an interval down by its largest units, rounded up to a second.
     *
     * @param interval the interval
     * @param units    how many units to show at most; those that are zero are skipped
     * @return the interval, such as {@code 2d 5h}, or zero seconds
     */
    public @NotNull String format(@NotNull Duration interval, int units) {
        final long total = (interval.toMillis() + 999) / 1000;
        final long[] amounts = {total / 604800, total / 86400 % 7, total / 3600 % 24, total / 60 % 60, total % 60};
        final String[] names = {this.weeks, this.days, this.hours, this.minutes, this.seconds};
        final StringJoiner text = new StringJoiner(" ");
        int shown = 0;
        for (int i = 0; i < amounts.length && shown < units; i++) {
            if (amounts[i] == 0) continue;
            text.add(amounts[i] + names[i]);
            shown++;
        }
        return shown == 0 ? 0 + this.seconds : text.toString();
    }
}
