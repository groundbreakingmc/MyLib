package com.github.groundbreakingmc.mylib.utils.time;

import org.jetbrains.annotations.NotNull;

/**
 * Formats durations with the unit names it was created with.
 */
public class TimeFormatter {

    private final TimeValues timeValues;

    /**
     * Creates a formatter.
     *
     * @param timeValues the unit names
     */
    public TimeFormatter(@NotNull TimeValues timeValues) {
        this.timeValues = timeValues;
    }

    /**
     * Formats a duration, see {@link TimeFormatterUtil#getTime}.
     *
     * @param totalSeconds the duration in seconds
     * @return the formatted duration
     */
    public @NotNull String getTime(long totalSeconds) {
        return TimeFormatterUtil.getTime(totalSeconds, this.timeValues);
    }
}
