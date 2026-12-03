
package com.github.groundbreakingmc.mylib.utils.time;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

/**
 * Formats durations into days, hours, minutes and seconds.
 */
@SuppressWarnings("unused")
@UtilityClass
public final class TimeFormatterUtil {

    /**
     * Formats a duration, such as {@code 1d0h5m} with the unit names {@code d}, {@code h},
     * {@code m} and {@code s}. Days are written only when there are any; after them, hours and
     * minutes are written even when they are 0. Seconds are written only when there are any.
     *
     * @param totalSeconds the duration in seconds
     * @param timeValues   the unit names
     * @return the formatted duration, empty for 0 seconds
     */
    public static @NotNull String getTime(long totalSeconds, @NotNull TimeValues timeValues) {
        final long days = totalSeconds / 86400;
        final long hours = (totalSeconds / 3600) % 24;
        final long minutes = (totalSeconds / 60) % 60;
        final long seconds = totalSeconds % 60;

        final StringBuilder formattedTime = new StringBuilder();

        if (days > 0) {
            formattedTime.append(days).append(timeValues.days());
        }

        final boolean lengthMoreThanZero = !formattedTime.isEmpty();
        if (hours > 0 || lengthMoreThanZero) {
            formattedTime.append(hours).append(timeValues.hours());
        }

        if (minutes > 0 || lengthMoreThanZero) {
            formattedTime.append(minutes).append(timeValues.minutes());
        }

        if (seconds > 0) {
            formattedTime.append(seconds).append(timeValues.seconds());
        }

        return formattedTime.toString();
    }
}