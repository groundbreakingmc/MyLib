package com.github.groundbreakingmc.mylib.config.exception;

import org.jetbrains.annotations.NotNull;

/**
 * Thrown when no serializer is found for a config value,
 * making it impossible to read the value by key.
 */
public final class SerializerNotFoundException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param path where the value is
     * @param type the type without a serializer
     */
    public SerializerNotFoundException(@NotNull String path, @NotNull Class<?> type) {
        super("No serializer found for path \"" + path + "\" and type \""
                + type.getName() + "\"");
    }

    /**
     * Creates the exception.
     *
     * @param path where the value is
     */
    public SerializerNotFoundException(@NotNull String path) {
        super("No serializer found for path \"" + path + "\"");
    }
}
