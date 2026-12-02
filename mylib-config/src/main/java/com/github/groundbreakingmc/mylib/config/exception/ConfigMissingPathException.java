package com.github.groundbreakingmc.mylib.config.exception;

import org.jetbrains.annotations.NotNull;

/**
 * Thrown when a required config path is missing or maps to {@code null}.
 */
public final class ConfigMissingPathException extends ConfigException {

    /**
     * Creates the exception.
     *
     * @param fileName the file, such as {@code messages/en.yml}
     * @param path     the missing path inside the file
     */
    public ConfigMissingPathException(@NotNull String fileName, @NotNull String path) {
        super(fileName, path, "is missing");
    }
}
