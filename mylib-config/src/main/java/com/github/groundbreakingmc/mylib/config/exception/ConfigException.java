package com.github.groundbreakingmc.mylib.config.exception;

import org.jetbrains.annotations.NotNull;

/**
 * A config file or a value in it that cannot be used. The message names the file and the path, so
 * whoever edits the file can find the mistake without a stack trace.
 */
public class ConfigException extends RuntimeException {

    /**
     * Creates the exception for a value.
     *
     * @param fileName the file, such as {@code messages/en.yml}
     * @param path     the path inside the file
     * @param problem  what is wrong with the value, such as {@code must be above 0}
     */
    public ConfigException(@NotNull String fileName, @NotNull String path, @NotNull String problem) {
        super(fileName + ", '" + path + "': " + problem);
    }

    /**
     * Creates the exception for a whole file.
     *
     * @param fileName the file, such as {@code messages/en.yml}
     * @param problem  what is wrong with the file
     */
    public ConfigException(@NotNull String fileName, @NotNull String problem) {
        super(fileName + ": " + problem);
    }

    /**
     * Creates the exception for a whole file that failed to load.
     *
     * @param fileName the file, such as {@code messages/en.yml}
     * @param problem  what is wrong with the file
     * @param cause    the failure
     */
    public ConfigException(@NotNull String fileName, @NotNull String problem, @NotNull Throwable cause) {
        super(fileName + ": " + problem, cause);
    }
}
