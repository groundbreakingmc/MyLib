package com.github.groundbreakingmc.mylib.collections.expiring;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Executor;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * A map whose entries expire, each after its own time. Backed by a Caffeine cache.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
@SuppressWarnings("unused")
public class SelfExpiringMap<K, V> {

    /**
     * Our own fork join pool for ExpiringMap cache operations.
     * <p>
     * By default, Caffeine uses ForkJoinPool.commonPool().
     * Using a dedicated pool ensures that other tasks using the common pool
     * cannot block cache operations.
     */
    private static final ForkJoinPool LOADER_POOL = new ForkJoinPool();

    private final Cache<K, ExpiringValue<V>> cache;
    private final TimeUnit timeUnit;

    /**
     * Creates a map that runs cache maintenance on its own fork-join pool.
     *
     * @param timeUnit the unit of the expiry times passed to {@link #put}
     */
    public SelfExpiringMap(@NotNull("TimeUnit can not be null, but it is!") TimeUnit timeUnit) {
        this(timeUnit, LOADER_POOL);
    }


    /**
     * Creates a map.
     *
     * @param timeUnit the unit of the expiry times passed to {@link #put}
     * @param executor runs cache maintenance
     */
    public SelfExpiringMap(@NotNull("TimeUnit can not be null, but it is!") TimeUnit timeUnit,
                           @NotNull("Executor can not be null, but it is!") Executor executor) {
        this.cache = Caffeine.newBuilder()
                .executor(executor)
                .expireAfter(new Expiry<K, ExpiringValue<V>>() {
                    @Override
                    public long expireAfterCreate(K k, ExpiringValue<V> expiringValue, long l) {
                        return expiringValue.duration;
                    }

                    @Override
                    public long expireAfterUpdate(K k, ExpiringValue<V> expiringValue, long currentTime, @NonNegative long currentDuration) {
                        return expiringValue.duration;
                    }

                    @Override
                    public long expireAfterRead(K k, ExpiringValue<V> expiringValue, long currentTime, @NonNegative long currentDuration) {
                        return currentDuration;
                    }
                })
                .build();

        this.timeUnit = timeUnit;
    }

    /**
     * Puts a value that expires after the given time.
     *
     * @param key            the key
     * @param value          the value
     * @param expiryDuration the time until the entry expires, in the unit of this map
     * @return the previous value, or {@code null} if there was none
     */
    public @Nullable V put(@NotNull K key, @NotNull V value, long expiryDuration) {
        final V old = this.get(key);
        final long counted = this.timeUnit.toNanos(expiryDuration);
        this.cache.put(key, new ExpiringValue<>(value, counted));
        return old;
    }

    /**
     * Returns the value of a key.
     *
     * @param key the key
     * @return the value, or {@code null} if there is none or it expired
     */
    public @Nullable V get(@NotNull K key) {
        return this.getOrDefault(key, null);
    }

    /**
     * Returns the value of a key, or a default.
     *
     * @param key          the key
     * @param defaultValue the value to return if there is none or it expired
     * @return the value, or {@code defaultValue}
     */
    @Contract("_, !null -> !null")
    public @Nullable V getOrDefault(@NotNull K key, @Nullable V defaultValue) {
        final ExpiringValue<V> value = this.cache.getIfPresent(key);
        return value != null ? value.value : defaultValue;
    }

    /**
     * Returns the value of a key, computing and putting it if there is none.
     *
     * @param key             the key
     * @param mappingFunction computes the value from the key
     * @param expiryDuration  the time until a computed entry expires, in nanoseconds
     * @return the value
     */
    public @Nullable V computeIfAbsent(@NotNull K key,
                                       @NotNull Function<? super K, ? extends V> mappingFunction,
                                       long expiryDuration) {
        final ExpiringValue<V> value = this.cache.get(key, (__) -> new ExpiringValue<>(mappingFunction.apply(key), expiryDuration));
        return value != null ? value.value : null;
    }

    /**
     * Checks whether a key has a value that has not expired.
     *
     * @param key the key
     * @return {@code true} if there is a value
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
     * Returns the number of entries. Expired entries may still be counted until the cache cleans
     * them up.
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

    private record ExpiringValue<V>(V value, long duration) {
    }
}
