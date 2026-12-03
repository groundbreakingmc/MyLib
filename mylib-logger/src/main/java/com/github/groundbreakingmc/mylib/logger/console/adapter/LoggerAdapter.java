package com.github.groundbreakingmc.mylib.logger.console.adapter;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Writes messages to the logger of the platform, such as a JUL or an SLF4J logger.
 */
public interface LoggerAdapter {

    /**
     * Logs a message at the {@link LogLevel#TRACE} level.
     *
     * @param message the message
     */
    void trace(@Nullable String message);

    /**
     * Logs a message with an exception at the {@link LogLevel#TRACE} level.
     *
     * @param message   the message
     * @param throwable the exception to log with its stack trace
     */
    void trace(@Nullable String message, @Nullable Throwable throwable);

    /**
     * Logs a message at the {@link LogLevel#DEBUG} level.
     *
     * @param message the message
     */
    void debug(@Nullable String message);

    /**
     * Logs a message with an exception at the {@link LogLevel#DEBUG} level.
     *
     * @param message   the message
     * @param throwable the exception to log with its stack trace
     */
    void debug(@Nullable String message, @Nullable Throwable throwable);

    /**
     * Logs a message at the {@link LogLevel#INFO} level.
     *
     * @param message the message
     */
    void info(@Nullable String message);

    /**
     * Logs a message with an exception at the {@link LogLevel#INFO} level.
     *
     * @param message   the message
     * @param throwable the exception to log with its stack trace
     */
    void info(@Nullable String message, @Nullable Throwable throwable);

    /**
     * Logs a message at the {@link LogLevel#WARN} level.
     *
     * @param message the message
     */
    void warn(@Nullable String message);

    /**
     * Logs a message with an exception at the {@link LogLevel#WARN} level.
     *
     * @param message   the message
     * @param throwable the exception to log with its stack trace
     */
    void warn(@Nullable String message, @Nullable Throwable throwable);

    /**
     * Logs a message at the {@link LogLevel#ERROR} level.
     *
     * @param message the message
     */
    void error(@Nullable String message);

    /**
     * Logs a message with an exception at the {@link LogLevel#ERROR} level.
     *
     * @param message   the message
     * @param throwable the exception to log with its stack trace
     */
    void error(@Nullable String message, @Nullable Throwable throwable);

    /**
     * Tells whether messages of the level are written.
     *
     * @param level the level to check
     * @return {@code true} if the underlying logger writes messages of this level
     */
    boolean isEnabled(@NotNull LogLevel level);
}
