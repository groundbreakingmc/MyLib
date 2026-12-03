package com.github.groundbreakingmc.mylib.logger.console;

import com.github.groundbreakingmc.mylib.logger.console.adapter.LogLevel;
import com.github.groundbreakingmc.mylib.logger.console.adapter.LoggerAdapter;
import com.github.groundbreakingmc.mylib.logger.console.adapter.impl.JulAdapter;
import com.github.groundbreakingmc.mylib.logger.console.adapter.impl.Slf4JAdapter;
import com.github.groundbreakingmc.mylib.logger.console.colorizer.AnsiColorTranslator;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * A logger for both {@code java.util.logging} and SLF4J that writes through the platform logger and
 * turns color codes into ANSI colors.
 */
public class Logger extends java.util.logging.Logger implements org.slf4j.Logger {

    private final LoggerAdapter adapter;

    private Logger(String name, LoggerAdapter adapter) {
        super(name, null);
        this.adapter = adapter;
    }

    // ============================================
    // PUBLIC API (SIMPLIFIED)
    // ============================================

    /**
     * Logs a message at the trace level.
     *
     * @param msg the message, with color codes
     */
    public void trace(@NotNull String msg) {
        this.adapter.trace(AnsiColorTranslator.translate(msg));
    }

    /**
     * Logs a message at the trace level.
     *
     * @param format the {@link String#format} pattern, with color codes
     * @param args   the arguments of the pattern
     */
    public void trace(@NotNull String format, @NotNull Object... args) {
        this.adapter.trace(AnsiColorTranslator.translate(
                String.format(format, args)
        ));
    }

    @Override
    public void trace(String msg, Throwable t) {
        this.adapter.trace(AnsiColorTranslator.translate(msg), t);
    }

    @Override
    public void finest(String msg) {
        this.trace(AnsiColorTranslator.translate(msg));
    }

    @Override
    public void finest(Supplier<String> msg) {
        if (this.adapter.isEnabled(LogLevel.TRACE)) {
            this.trace(AnsiColorTranslator.translate(
                    msg.get()
            ));
        }
    }

    @Override
    public void debug(String msg) {
        this.adapter.debug(AnsiColorTranslator.translate(msg));
    }

    @Override
    public void debug(String format, Object... args) {
        this.adapter.debug(AnsiColorTranslator.translate(
                String.format(format, args)
        ));
    }

    @Override
    public void debug(String msg, Throwable t) {
        this.adapter.debug(AnsiColorTranslator.translate(msg), t);
    }

    @Override
    public void fine(String msg) {
        this.debug(AnsiColorTranslator.translate(msg));
    }

    @Override
    public void fine(Supplier<String> msg) {
        if (this.adapter.isEnabled(LogLevel.DEBUG)) {
            this.debug(AnsiColorTranslator.translate(
                    msg.get()
            ));
        }
    }

    @Override
    public void info(String msg) {
        this.adapter.info(AnsiColorTranslator.translate(msg));
    }

    @Override
    public void info(String format, Object... args) {
        this.adapter.info(AnsiColorTranslator.translate(
                String.format(format, args)
        ));
    }

    @Override
    public void info(String msg, Throwable t) {
        this.adapter.info(AnsiColorTranslator.translate(msg), t);
    }

    @Override
    public void info(Supplier<String> msg) {
        if (this.adapter.isEnabled(LogLevel.INFO)) {
            this.info(AnsiColorTranslator.translate(
                    msg.get()
            ));
        }
    }

    @Override
    public void warn(String msg) {
        this.adapter.warn(AnsiColorTranslator.translate(msg));
    }

    @Override
    public void warn(String format, Object... args) {
        this.adapter.warn(AnsiColorTranslator.translate(
                String.format(format, args)
        ));
    }

    @Override
    public void warn(String msg, Throwable t) {
        this.adapter.warn(AnsiColorTranslator.translate(msg), t);
    }

    @Override
    public void warning(String msg) {
        this.warn(AnsiColorTranslator.translate(msg));
    }

    @Override
    public void warning(Supplier<String> msg) {
        if (this.adapter.isEnabled(LogLevel.WARN)) {
            this.warn(AnsiColorTranslator.translate(
                    msg.get()
            ));
        }
    }

    @Override
    public void error(String msg) {
        this.adapter.error(AnsiColorTranslator.translate(msg));
    }

    @Override
    public void error(String format, Object... args) {
        this.adapter.error(AnsiColorTranslator.translate(
                String.format(format, args)
        ));
    }

    @Override
    public void error(String msg, Throwable t) {
        this.adapter.error(AnsiColorTranslator.translate(msg), t);
    }

    @Override
    public void severe(String msg) {
        this.error(AnsiColorTranslator.translate(msg));
    }

    @Override
    public void severe(Supplier<String> msg) {
        if (this.adapter.isEnabled(LogLevel.ERROR)) {
            this.error(AnsiColorTranslator.translate(
                    msg.get()
            ));
        }
    }

    // ============================================
    // FACTORY METHODS
    // ============================================

    /**
     * Wraps a JUL logger.
     *
     * <p>On Bukkit and BungeeCord, pass {@code plugin.getLogger()}.
     *
     * @param julLogger the logger to write to
     * @return the wrapper
     */
    public static @NotNull Logger create(@NotNull java.util.logging.Logger julLogger) {
        return new Logger(
                julLogger.getName(),
                new JulAdapter(julLogger)
        );
    }

    /**
     * Wraps an SLF4J logger.
     *
     * <p>On Velocity, pass the logger the proxy injects into the plugin.
     *
     * @param slf4jLogger the logger to write to
     * @return the wrapper
     */
    public static @NotNull Logger create(@NotNull org.slf4j.Logger slf4jLogger) {
        return new Logger(
                slf4jLogger.getName(),
                new Slf4JAdapter(slf4jLogger)
        );
    }

    // ============================================
    // SLF4J COMPATIBILITY (MARKERS)
    // ============================================

    @Override
    public void trace(org.slf4j.Marker marker, String msg) {
        this.trace(msg);
    }

    @Override
    public void trace(org.slf4j.Marker marker, String format, Object arg) {
        this.trace(format, arg);
    }

    @Override
    public void trace(org.slf4j.Marker marker, String format, Object arg1, Object arg2) {
        this.trace(format, arg1, arg2);
    }

    @Override
    public void trace(org.slf4j.Marker marker, String format, Object... args) {
        this.trace(format, args);
    }

    @Override
    public void trace(org.slf4j.Marker marker, String msg, Throwable t) {
        this.trace(msg, t);
    }

    @Override
    public void debug(org.slf4j.Marker marker, String msg) {
        this.debug(msg);
    }

    @Override
    public void debug(org.slf4j.Marker marker, String format, Object arg) {
        this.debug(format, arg);
    }

    @Override
    public void debug(org.slf4j.Marker marker, String format, Object arg1, Object arg2) {
        this.debug(format, arg1, arg2);
    }

    @Override
    public void debug(org.slf4j.Marker marker, String format, Object... args) {
        this.debug(format, args);
    }

    @Override
    public void debug(org.slf4j.Marker marker, String msg, Throwable t) {
        this.debug(msg, t);
    }

    @Override
    public void info(org.slf4j.Marker marker, String msg) {
        this.info(msg);
    }

    @Override
    public void info(org.slf4j.Marker marker, String format, Object arg) {
        this.info(format, arg);
    }

    @Override
    public void info(org.slf4j.Marker marker, String format, Object arg1, Object arg2) {
        this.info(format, arg1, arg2);
    }

    @Override
    public void info(org.slf4j.Marker marker, String format, Object... args) {
        this.info(format, args);
    }

    @Override
    public void info(org.slf4j.Marker marker, String msg, Throwable t) {
        this.info(msg, t);
    }

    @Override
    public void warn(org.slf4j.Marker marker, String msg) {
        this.warn(msg);
    }

    @Override
    public void warn(org.slf4j.Marker marker, String format, Object arg) {
        this.warn(format, arg);
    }

    @Override
    public void warn(org.slf4j.Marker marker, String format, Object arg1, Object arg2) {
        this.warn(format, arg1, arg2);
    }

    @Override
    public void warn(org.slf4j.Marker marker, String format, Object... args) {
        this.warn(format, args);
    }

    @Override
    public void warn(org.slf4j.Marker marker, String msg, Throwable t) {
        this.warn(msg, t);
    }

    @Override
    public void error(org.slf4j.Marker marker, String msg) {
        this.error(msg);
    }

    @Override
    public void error(org.slf4j.Marker marker, String format, Object arg) {
        this.error(format, arg);
    }

    @Override
    public void error(org.slf4j.Marker marker, String format, Object arg1, Object arg2) {
        this.error(format, arg1, arg2);
    }

    @Override
    public void error(org.slf4j.Marker marker, String format, Object... args) {
        this.error(format, args);
    }

    @Override
    public void error(org.slf4j.Marker marker, String msg, Throwable t) {
        this.error(msg, t);
    }

    // ============================================
    // SLF4J COMPATIBILITY (ENABLED CHECKS)
    // ============================================

    @Override
    public boolean isTraceEnabled() {
        return this.adapter.isEnabled(LogLevel.TRACE);
    }

    @Override
    public boolean isTraceEnabled(org.slf4j.Marker marker) {
        return this.isTraceEnabled();
    }

    @Override
    public boolean isDebugEnabled() {
        return this.adapter.isEnabled(LogLevel.DEBUG);
    }

    @Override
    public boolean isDebugEnabled(org.slf4j.Marker marker) {
        return this.isDebugEnabled();
    }

    @Override
    public boolean isInfoEnabled() {
        return this.adapter.isEnabled(LogLevel.INFO);
    }

    @Override
    public boolean isInfoEnabled(org.slf4j.Marker marker) {
        return this.isInfoEnabled();
    }

    @Override
    public boolean isWarnEnabled() {
        return this.adapter.isEnabled(LogLevel.WARN);
    }

    @Override
    public boolean isWarnEnabled(org.slf4j.Marker marker) {
        return this.isWarnEnabled();
    }

    @Override
    public boolean isErrorEnabled() {
        return this.adapter.isEnabled(LogLevel.ERROR);
    }

    @Override
    public boolean isErrorEnabled(org.slf4j.Marker marker) {
        return this.isErrorEnabled();
    }

    // ============================================
    // SLF4J COMPATIBILITY (VARARGS)
    // ============================================

    @Override
    public void trace(String format, Object arg) {
        this.trace(format, new Object[]{arg});
    }

    @Override
    public void trace(String format, Object arg1, Object arg2) {
        this.trace(format, new Object[]{arg1, arg2});
    }

    @Override
    public void debug(String format, Object arg) {
        this.debug(format, new Object[]{arg});
    }

    @Override
    public void debug(String format, Object arg1, Object arg2) {
        this.debug(format, new Object[]{arg1, arg2});
    }

    @Override
    public void info(String format, Object arg) {
        this.info(format, new Object[]{arg});
    }

    @Override
    public void info(String format, Object arg1, Object arg2) {
        this.info(format, new Object[]{arg1, arg2});
    }

    @Override
    public void warn(String format, Object arg) {
        this.warn(format, new Object[]{arg});
    }

    @Override
    public void warn(String format, Object arg1, Object arg2) {
        this.warn(format, new Object[]{arg1, arg2});
    }

    @Override
    public void error(String format, Object arg) {
        this.error(format, new Object[]{arg});
    }

    @Override
    public void error(String format, Object arg1, Object arg2) {
        this.error(format, new Object[]{arg1, arg2});
    }
}
