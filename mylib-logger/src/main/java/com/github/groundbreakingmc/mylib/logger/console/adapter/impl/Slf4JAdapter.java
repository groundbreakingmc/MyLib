package com.github.groundbreakingmc.mylib.logger.console.adapter.impl;

import com.github.groundbreakingmc.mylib.logger.console.adapter.LogLevel;
import com.github.groundbreakingmc.mylib.logger.console.adapter.LoggerAdapter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Writes messages to an SLF4J {@link org.slf4j.Logger}.
 */
public class Slf4JAdapter implements LoggerAdapter {

    private final org.slf4j.Logger logger;

    /**
     * Creates an adapter that writes to the given logger.
     *
     * @param logger the SLF4J logger to write to
     */
    public Slf4JAdapter(@NotNull org.slf4j.Logger logger) {
        this.logger = logger;
    }

    @Override
    public void trace(@Nullable String message) {
        this.logger.trace(message);
    }

    @Override
    public void trace(@Nullable String message, @Nullable Throwable throwable) {
        this.logger.trace(message, throwable);
    }

    @Override
    public void debug(@Nullable String message) {
        this.logger.debug(message);
    }

    @Override
    public void debug(@Nullable String message, @Nullable Throwable throwable) {
        this.logger.debug(message, throwable);
    }

    @Override
    public void info(@Nullable String message) {
        this.logger.info(message);
    }

    @Override
    public void info(@Nullable String message, @Nullable Throwable throwable) {
        this.logger.info(message, throwable);
    }

    @Override
    public void warn(@Nullable String message) {
        this.logger.warn(message);
    }

    @Override
    public void warn(@Nullable String message, @Nullable Throwable throwable) {
        this.logger.warn(message, throwable);
    }

    @Override
    public void error(@Nullable String message) {
        this.logger.error(message);
    }

    @Override
    public void error(@Nullable String message, @Nullable Throwable throwable) {
        this.logger.error(message, throwable);
    }

    @Override
    public boolean isEnabled(@NotNull LogLevel level) {
        return switch (level) {
            case TRACE -> this.logger.isTraceEnabled();
            case DEBUG -> this.logger.isDebugEnabled();
            case INFO -> this.logger.isInfoEnabled();
            case WARN -> this.logger.isWarnEnabled();
            case ERROR -> this.logger.isErrorEnabled();
        };
    }
}
