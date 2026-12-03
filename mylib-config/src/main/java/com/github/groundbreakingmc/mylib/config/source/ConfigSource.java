package com.github.groundbreakingmc.mylib.config.source;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Backend-agnostic raw read interface.
 * <p>
 * All methods return {@code null} when the path is absent — no defaults,
 * no throwing. That is the responsibility of {@link com.github.groundbreakingmc.mylib.config.Config}.
 * <p>
 * Implementations: {@link ConfigurateSource}, {@link LightbendSource}, and {@code BukkitYamlSource}
 * from mylib-bukkit.
 */
public interface ConfigSource {

    /**
     * Reads a string.
     *
     * @param path the dotted path
     * @return the value, or {@code null} if there is none
     */
    @Nullable String str(@NotNull String path);

    /**
     * Reads a boolean.
     *
     * @param path the dotted path
     * @return the value, or {@code null} if there is none
     */
    @Nullable Boolean bool(@NotNull String path);

    /**
     * Reads an {@code int}.
     *
     * @param path the dotted path
     * @return the value, or {@code null} if there is none
     */
    @Nullable Integer integer(@NotNull String path);

    /**
     * Reads a {@code long}.
     *
     * @param path the dotted path
     * @return the value, or {@code null} if there is none
     */
    @Nullable Long lng(@NotNull String path);

    /**
     * Reads a {@code double}.
     *
     * @param path the dotted path
     * @return the value, or {@code null} if there is none
     */
    @Nullable Double decimal(@NotNull String path);

    /**
     * Reads a list. Elements may be strings, numbers, booleans, or nested maps and lists.
     *
     * @param path the dotted path
     * @return the list, or {@code null} if there is none
     */
    @Nullable List<?> list(@NotNull String path);

    /**
     * Reads a map. Values may be strings, numbers, booleans, or nested maps and lists.
     *
     * @param path the dotted path
     * @return the map, or {@code null} if there is none
     */
    @Nullable Map<?, ?> map(@NotNull String path);

    /**
     * Returns a section as a source of its own.
     *
     * @param path the dotted path
     * @return the section, or {@code null} if there is none
     */
    @Nullable ConfigSource section(@NotNull String path);

    /**
     * Reads a value of any type.
     *
     * @param path the dotted path
     * @return the value, or {@code null} if there is none
     */
    @Nullable Object raw(@NotNull String path);

    /**
     * Returns the keys of this source.
     *
     * @param deep {@code true} to also list the keys inside sections, as dotted paths such as {@code a.b}
     * @return a new set of the keys, in the order of the file
     */
    @NotNull Set<String> keys(boolean deep);
}
