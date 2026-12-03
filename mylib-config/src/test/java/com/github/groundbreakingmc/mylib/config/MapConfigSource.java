package com.github.groundbreakingmc.mylib.config;

import com.github.groundbreakingmc.mylib.config.source.ConfigSource;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Minimal {@link ConfigSource} backed by a flat {@link Map}.
 * Used in unit tests — no file I/O, no Bukkit dependency.
 *
 * <p>Every typed accessor delegates to {@link #raw}: callers put whatever type
 * they need under a key and the accessor returns it if it matches, {@code null} otherwise.
 */
final class MapConfigSource implements ConfigSource {

    private final Map<String, Object> data;

    MapConfigSource(Map<String, Object> data) {
        this.data = data;
    }

    @Override
    public @Nullable Object raw(String path) {
        return data.get(path);
    }

    @Override
    public @Nullable String str(String path) {
        final Object v = data.get(path);
        return v instanceof String s ? s : null;
    }

    @Override
    public @Nullable Boolean bool(String path) {
        final Object v = data.get(path);
        return v instanceof Boolean b ? b : null;
    }

    @Override
    public @Nullable Integer integer(String path) {
        final Object v = data.get(path);
        return v instanceof Integer i ? i : null;
    }

    @Override
    public @Nullable Long lng(String path) {
        final Object v = data.get(path);
        if (v instanceof Long l) return l;
        if (v instanceof Integer i) return i.longValue();
        return null;
    }

    @Override
    public @Nullable Double decimal(String path) {
        final Object v = data.get(path);
        if (v instanceof Double d) return d;
        if (v instanceof Number n) return n.doubleValue();
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public @Nullable List<?> list(String path) {
        final Object v = data.get(path);
        return v instanceof List<?> l ? l : null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public @Nullable Map<String, ?> map(String path) {
        final Object v = data.get(path);
        return v instanceof Map<?, ?> m ? (Map<String, ?>) m : null;
    }

    @Override
    public @Nullable ConfigSource section(String path) {
        final Object v = data.get(path);
        if (!(v instanceof Map<?, ?> m)) return null;
        final Map<String, Object> section = new java.util.HashMap<>();
        m.forEach((k, val) -> section.put(k.toString(), val));
        return new MapConfigSource(section);
    }

    @Override
    public Set<String> keys(boolean deep) {
        return data.keySet();
    }
}
