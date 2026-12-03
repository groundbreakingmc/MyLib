package com.github.groundbreakingmc.mylib.collections.expiring;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * A thread-safe map on a Caffeine cache whose entries expire a fixed time after they were written.
 * Keys and values can not be {@code null}.
 *
 * @param <K> the type of the keys
 * @param <V> the type of the values
 */
@SuppressWarnings("unused") // I don't wanna see suggestions from IDEA
public final class ExpiringMap<K, V> {

    /**
     * Our own fork join pool for ExpiringMap cache operations.
     * <p>
     * By default, Caffeine uses ForkJoinPool.commonPool().
     * Using a dedicated pool ensures that other tasks using the common pool
     * cannot block cache operations.
     */
    private static final ForkJoinPool LOADER_POOL = new ForkJoinPool();

    private final Cache<K, V> cache;

    /**
     * Creates a map that runs its cache maintenance on a pool shared by all expiring maps.
     *
     * @param duration how long an entry lives after it was written
     * @param timeUnit the unit of {@code duration}
     */
    public ExpiringMap(long duration, @NotNull("TimeUnit can not be null, but it is!") TimeUnit timeUnit) {
        this(duration, timeUnit, LOADER_POOL);
    }

    /**
     * Creates a map that runs its cache maintenance on the given executor.
     *
     * @param duration how long an entry lives after it was written
     * @param timeUnit the unit of {@code duration}
     * @param executor runs the cache maintenance and removal
     * @throws IllegalArgumentException if {@code duration} is negative
     */
    public ExpiringMap(long duration,
                       @NotNull("TimeUnit can not be null, but it is!") TimeUnit timeUnit,
                       @NotNull("Executor can not be null, but it is!") Executor executor) {
        this.cache = Caffeine.newBuilder()
                .executor(executor)
                .expireAfterWrite(duration, timeUnit)
                .build();
    }

    /**
     * Puts a value and restarts its lifetime.
     *
     * @param key   the key
     * @param value the value
     * @return the value the key had before, or {@code null} if it had none
     */
    public @Nullable V put(@NotNull K key, @NotNull V value) {
        final V old = this.get(key);
        this.cache.put(key, value);
        return old;
    }

    /**
     * Returns the value of a key that has not expired.
     *
     * @param key the key
     * @return the value, or {@code null} if the key has none
     */
    public @Nullable V get(@NotNull K key) {
        return this.cache.getIfPresent(key);
    }

    /**
     * Returns the value of a key that has not expired, or the given default.
     *
     * @param key          the key
     * @param defaultValue the value returned when the key has none
     * @return the value, or {@code defaultValue} if the key has none
     */
    public @Nullable V getOrDefault(@NotNull K key, @Nullable V defaultValue) {
        final V value;
        return (value = this.cache.getIfPresent(key)) == null ? defaultValue : value;
    }

    /**
     * Returns the value of a key that has not expired, or a default made for the key. The default
     * is not stored.
     *
     * @param key          the key
     * @param defaultValue makes the value returned when the key has none
     * @return the value, or the result of {@code defaultValue} if the key has none
     */
    public @Nullable V getOrDefault(@NotNull K key, @NotNull Function<K, V> defaultValue) {
        final V value;
        return (value = this.cache.getIfPresent(key)) == null ? defaultValue.apply(key) : value;
    }

    /**
     * Returns the value of a key, computing and storing it if the key has none. The computation
     * runs at most once at a time per key.
     *
     * @param key             the key
     * @param mappingFunction computes the value; a {@code null} result is not stored
     * @return the value, or {@code null} if the key had none and the function returned {@code null}
     */
    public @Nullable V computeIfAbsent(@NotNull K key,
                                       @NotNull Function<? super K, ? extends V> mappingFunction) {
        return this.cache.get(key, mappingFunction);
    }

    /**
     * Tells whether a key has a value that has not expired.
     *
     * @param key the key
     * @return whether the key has a value
     */
    public boolean containsKey(@NotNull K key) {
        return this.cache.getIfPresent(key) != null;
    }

    /**
     * Removes the value of a key.
     *
     * @param key the key
     */
    public void remove(@NotNull K key) {
        this.cache.invalidate(key);
    }

    /**
     * Returns the number of entries, which may still count entries that expired but are not yet
     * removed.
     *
     * @return the estimated number of entries
     */
    public long size() {
        return this.cache.estimatedSize();
    }

    /**
     * Removes all entries.
     */
    public void clear() {
        this.cache.invalidateAll();
    }

    /**
     * Returns a view of the entries as a map. Changes to the view change this map.
     *
     * @return the view of the entries
     */
    public @NotNull ConcurrentMap<K, V> asMap() {
        return this.cache.asMap();
    }
}
