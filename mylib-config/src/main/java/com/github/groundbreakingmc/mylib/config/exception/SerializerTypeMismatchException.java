package com.github.groundbreakingmc.mylib.config.exception;

import org.jetbrains.annotations.NotNull;

/**
 * Thrown when a {@link com.github.groundbreakingmc.mylib.config.ConfigSerializer}
 * receives a value whose runtime type does not match the expected type.
 *
 * <p>Example: a {@code SoundSerializer} that expects {@link String}
 * but finds an {@link Integer} in the config at the given path.
 */
public final class SerializerTypeMismatchException extends RuntimeException {

    private final String path;
    private final Class<?> expectedType;
    private final Class<?> actualType;

    /**
     * Creates the exception.
     *
     * @param path         where the value is
     * @param expectedType the type the serializer expects
     * @param actualType   the type of the value
     */
    public SerializerTypeMismatchException(@NotNull String path, @NotNull Class<?> expectedType, @NotNull Class<?> actualType) {
        super("Type mismatch at path '" + path + "': "
                + "expected " + expectedType.getSimpleName()
                + ", got " + actualType.getSimpleName());
        this.path = path;
        this.expectedType = expectedType;
        this.actualType = actualType;
    }

    /**
     * Returns where the value is.
     *
     * @return the path
     */
    public @NotNull String getPath() {
        return path;
    }

    /**
     * Returns the type the serializer expects.
     *
     * @return the type
     */
    public @NotNull Class<?> getExpectedType() {
        return expectedType;
    }

    /**
     * Returns the type of the value.
     *
     * @return the type
     */
    public @NotNull Class<?> getActualType() {
        return actualType;
    }
}
