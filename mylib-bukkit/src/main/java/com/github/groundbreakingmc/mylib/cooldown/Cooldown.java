package com.github.groundbreakingmc.mylib.cooldown;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Remembers when each key, such as a player's UUID, last started a cooldown. Thread-safe.
 *
 * <p>The length of the cooldown is given on each call, so a reloaded config applies at once.
 * An entry is dropped when it is checked after it has run out; {@link #removeExpired(Duration)}
 * drops the entries that nobody checks anymore.
 *
 * @param <K> the key type
 */
public final class Cooldown<K> {

    private final Map<K, Long> startedAt = new HashMap<>();

    /**
     * Starts the cooldown of a key, or starts it again.
     *
     * @param key the key
     */
    public synchronized void start(@NotNull K key) {
        this.startedAt.put(key, System.currentTimeMillis());
    }

    /**
     * Tells how long a key still has to wait.
     *
     * @param key    the key
     * @param length how long the cooldown lasts
     * @return the time left, or zero if the cooldown is over or never started
     */
    public synchronized @NotNull Duration left(@NotNull K key, @NotNull Duration length) {
        final Long started = this.startedAt.get(key);
        if (started == null) return Duration.ZERO;

        final long millisLeft = started + length.toMillis() - System.currentTimeMillis();
        if (millisLeft <= 0) {
            this.startedAt.remove(key);
            return Duration.ZERO;
        }
        return Duration.ofMillis(millisLeft);
    }

    /**
     * Starts the cooldown of a key if it is over, in one step.
     *
     * @param key    the key
     * @param length how long the cooldown lasts
     * @return zero if the cooldown started, otherwise the time left
     */
    public synchronized @NotNull Duration use(@NotNull K key, @NotNull Duration length) {
        final Duration left = this.left(key, length);
        if (left.isZero()) this.start(key);
        return left;
    }

    /**
     * Drops the entries whose cooldown is over.
     *
     * @param length how long the cooldown lasts
     */
    public synchronized void removeExpired(@NotNull Duration length) {
        final long expiredBefore = System.currentTimeMillis() - length.toMillis();
        this.startedAt.values().removeIf(started -> started <= expiredBefore);
    }
}
