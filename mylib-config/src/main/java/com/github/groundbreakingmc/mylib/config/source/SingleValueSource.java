package com.github.groundbreakingmc.mylib.config.source;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * {@link ConfigSource} that holds a single raw value under the key {@code "value"}.
 */
public final class SingleValueSource implements ConfigSource {

    private final @Nullable Object value;

    /**
     * Creates a source that holds one value.
     *
     * @param value the value returned for the key {@code "value"}, or {@code null} for none
     */
    public SingleValueSource(@Nullable Object value) {
        this.value = value;
    }

    @Override
    public @Nullable String str(@NotNull String path) {
        return "value".equals(path) && this.value != null ? this.value.toString() : null;
    }

    @Override
    public @Nullable Boolean bool(@NotNull String path) {
        return "value".equals(path) && this.value instanceof Boolean bool ? bool : null;
    }

    @Override
    public @Nullable Integer integer(@NotNull String path) {
        return "value".equals(path) && this.value instanceof Number numb ? numb.intValue() : null;
    }

    @Override
    public @Nullable Long lng(@NotNull String path) {
        return "value".equals(path) && this.value instanceof Number numb ? numb.longValue() : null;
    }

    @Override
    public @Nullable Double decimal(@NotNull String path) {
        return "value".equals(path) && this.value instanceof Number numb ? numb.doubleValue() : null;
    }

    @Override
    public @Nullable List<?> list(@NotNull String path) {
        return "value".equals(path) && this.value instanceof List<?> list ? list : null;
    }

    @Override
    public @Nullable Map<String, ?> map(@NotNull String path) {
        if (!"value".equals(path) || !(this.value instanceof Map<?, ?> map)) return null;
        @SuppressWarnings("unchecked") final Map<String, ?> typed = (Map<String, ?>) map;
        return typed;
    }

    @Override
    public @Nullable ConfigSource section(@NotNull String path) {
        return null;
    }

    @Override
    public @Nullable Object raw(@NotNull String path) {
        return "value".equals(path) ? this.value : null;
    }

    @Override
    public @NotNull Set<String> keys(boolean deep) {
        return Collections.singleton("value");
    }
}
