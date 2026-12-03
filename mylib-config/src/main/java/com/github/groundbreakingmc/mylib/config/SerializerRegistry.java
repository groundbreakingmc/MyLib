package com.github.groundbreakingmc.mylib.config;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps types to their {@link ConfigSerializer} implementations.
 * <p>
 * Register custom types via {@link #register} before calling
 * {@link ConfigFactory.Builder#load()}.
 * <p>
 * {@code BukkitConfig} from mylib-bukkit calls {@link #registerIfAbsent} internally for Bukkit types —
 * your own registrations always take precedence.
 */
public final class SerializerRegistry {

    private final Map<Class<?>, ConfigSerializer<?>> serializers = new HashMap<>();

    /**
     * Registers (or replaces) the serializer for {@code type}.
     *
     * @param type       the type
     * @param serializer the serializer
     * @return this registry
     */
    public <T> @NotNull SerializerRegistry register(@NotNull Class<T> type, @NotNull ConfigSerializer<T> serializer) {
        this.serializers.put(type, serializer);
        return this;
    }

    /**
     * Registers the serializer for {@code type} only if none is registered yet.
     * Used internally by {@code BukkitConfig} so user registrations always win.
     *
     * @param type       the type
     * @param serializer the serializer
     * @return this registry
     */
    public <T> @NotNull SerializerRegistry registerIfAbsent(@NotNull Class<T> type, @NotNull ConfigSerializer<T> serializer) {
        this.serializers.putIfAbsent(type, serializer);
        return this;
    }

    /**
     * Returns the serializer of a type.
     *
     * @param type the type
     * @param <T>  the type
     * @return the serializer, or {@code null} if none is registered
     */
    @SuppressWarnings("unchecked")
    public <T> @Nullable ConfigSerializer<T> get(@NotNull Class<T> type) {
        return (ConfigSerializer<T>) this.serializers.get(type);
    }
}
