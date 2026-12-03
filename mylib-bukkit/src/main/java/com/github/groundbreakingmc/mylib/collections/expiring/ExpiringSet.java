package com.github.groundbreakingmc.mylib.collections.expiring;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * A set whose elements expire a fixed time after they are added.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unused")
public final class ExpiringSet<E> {

    private final ExpiringMap<E, Long> cache;
    private final long lifetime;

    /**
     * Creates a set.
     *
     * @param duration how long an element stays
     * @param unit     the unit of {@code duration}
     */
    public ExpiringSet(long duration, @NotNull("TimeUnit can not be null, but it is!") TimeUnit unit) {
        this.cache = new ExpiringMap<>(duration, unit);
        this.lifetime = unit.toMillis(duration);
    }

    /**
     * Creates a set.
     *
     * @param duration how long an element stays
     * @param timeUnit the unit of {@code duration}
     * @param executor runs cache maintenance
     */
    public ExpiringSet(long duration,
                       @NotNull("TimeUnit can not be null, but it is!") TimeUnit timeUnit,
                       @NotNull("Executor can not be null, but it is!") Executor executor) {
        this.cache = new ExpiringMap<>(duration, timeUnit, executor);
        this.lifetime = timeUnit.toMillis(duration);
    }

    /**
     * Adds an element, or restarts its time if it is already in the set.
     *
     * @param item the element
     * @return {@code true} if the element was not in the set
     */
    public boolean add(@NotNull E item) {
        return this.cache.put(item, System.currentTimeMillis() + this.lifetime) == null;
    }

    /**
     * Checks whether an element is in the set and has not expired.
     *
     * @param element the element
     * @return {@code true} if it is in the set
     */
    public boolean contains(@NotNull E element) {
        final Long timeout = this.cache.get(element);
        return timeout != null && timeout > System.currentTimeMillis();
    }

    /**
     * Removes an element.
     *
     * @param element the element
     */
    public void remove(@NotNull E element) {
        this.cache.remove(element);
    }

    /**
     * Removes all elements.
     */
    public void clear() {
        this.cache.clear();
    }

    /**
     * Returns the elements with the times they expire at.
     *
     * @return a live view: each element maps to its expiry time in epoch milliseconds
     */
    public @NotNull ConcurrentMap<E, Long> asMap() {
        return this.cache.asMap();
    }
}
