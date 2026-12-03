package com.github.groundbreakingmc.mylib.logger.console.adapter.impl;

import com.github.groundbreakingmc.mylib.logger.console.adapter.LogLevel;
import com.github.groundbreakingmc.mylib.logger.console.adapter.LoggerAdapter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.logging.Level;

/**
 * Writes messages to a {@link java.util.logging.Logger}, mapping trace to {@link Level#FINEST},
 * debug to {@link Level#FINE}, warn to {@link Level#WARNING} and error to {@link Level#SEVERE}.
 */
public class JulAdapter implements LoggerAdapter {

    private final java.util.logging.Logger logger;

    /**
     * Creates an adapter that writes to the given logger.
     *
     * @param logger the JUL logger to write to
     */
    public JulAdapter(@NotNull java.util.logging.Logger logger) {
        this.logger = logger;
    }

    @Override
    public void trace(@Nullable String message) {
        this.logger.log(Level.FINEST, message);
    }

    @Override
    public void trace(@Nullable String message, @Nullable Throwable throwable) {
        this.logger.log(Level.FINEST, message, throwable);
    }

    @Override
    public void debug(@Nullable String message) {
        this.logger.log(Level.FINE, message);
    }

    @Override
    public void debug(@Nullable String message, @Nullable Throwable throwable) {
        this.logger.log(Level.FINE, message, throwable);
    }

    @Override
    public void info(@Nullable String message) {
        this.logger.log(Level.INFO, message);
    }

    @Override
    public void info(@Nullable String message, @Nullable Throwable throwable) {
        this.logger.log(Level.INFO, message, throwable);
    }

    @Override
    public void warn(@Nullable String message) {
        this.logger.log(Level.WARNING, message);
    }

    @Override
    public void warn(@Nullable String message, @Nullable Throwable throwable) {
        this.logger.log(Level.WARNING, message, throwable);
    }

    @Override
    public void error(@Nullable String message) {
        this.logger.log(Level.SEVERE, message);
    }

    @Override
    public void error(@Nullable String message, @Nullable Throwable throwable) {
        this.logger.log(Level.SEVERE, message, throwable);
    }

    @Override
    public boolean isEnabled(@NotNull LogLevel level) {
        return this.logger.isLoggable(this.toJulLevel(level));
    }

    private Level toJulLevel(LogLevel level) {
        return switch (level) {
            case TRACE -> Level.FINEST;
            case DEBUG -> Level.FINE;
            case INFO -> Level.INFO;
            case WARN -> Level.WARNING;
            case ERROR -> Level.SEVERE;
        };
    }
}
