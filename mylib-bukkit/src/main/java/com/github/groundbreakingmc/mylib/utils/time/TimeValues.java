package com.github.groundbreakingmc.mylib.utils.time;

import org.jetbrains.annotations.NotNull;

/**
 * The names of the time units, written after the numbers.
 *
 * @param days    the name of days
 * @param hours   the name of hours
 * @param minutes the name of minutes
 * @param seconds the name of seconds
 */
public record TimeValues(
        String days,
        String hours,
        String minutes,
        String seconds
) {

    /**
     * Creates the unit names.
     *
     * @param days    the name of days
     * @param hours   the name of hours
     * @param minutes the name of minutes
     * @param seconds the name of seconds
     */
    public TimeValues(@NotNull String days,
                      @NotNull String hours,
                      @NotNull String minutes,
                      @NotNull String seconds) {
        this.days = days;
        this.hours = hours;
        this.minutes = minutes;
        this.seconds = seconds;
    }
}
