package com.github.groundbreakingmc.mylib.collections.weighted;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.ToLongFunction;

/**
 * Picks items at random, each with a chance in proportion to its weight. Immutable and thread-safe.
 *
 * @param <T> the item type
 */
public final class WeightedRandom<T> {

    private final List<T> items;
    /** The sum of the weights up to and including each item. */
    private final long[] bounds;

    private WeightedRandom(@NotNull List<T> items, long @NotNull [] bounds) {
        this.items = items;
        this.bounds = bounds;
    }

    /**
     * Creates a picker. An item with weight 0 is never picked.
     *
     * @param items  the items
     * @param weight reads the weight of an item
     * @param <T>    the item type
     * @return the picker
     * @throws IllegalArgumentException if a weight is negative or all are 0
     */
    public static <T> @NotNull WeightedRandom<T> of(@NotNull Collection<T> items, @NotNull ToLongFunction<T> weight) {
        final List<T> kept = new ArrayList<>(items.size());
        final long[] bounds = new long[items.size()];
        long total = 0;
        for (final T item : items) {
            final long itemWeight = weight.applyAsLong(item);
            if (itemWeight < 0) throw new IllegalArgumentException("Negative weight " + itemWeight + " of " + item);
            if (itemWeight == 0) continue;
            total = Math.addExact(total, itemWeight);
            bounds[kept.size()] = total;
            kept.add(item);
        }
        if (total == 0) throw new IllegalArgumentException("No item has a weight above 0");
        return new WeightedRandom<>(List.copyOf(kept), Arrays.copyOf(bounds, kept.size()));
    }

    /**
     * Picks an item.
     *
     * @return the item
     */
    public @NotNull T next() {
        final long roll = ThreadLocalRandom.current().nextLong(this.bounds[this.bounds.length - 1]);
        int low = 0;
        int high = this.bounds.length - 1;
        while (low < high) {
            final int middle = (low + high) >>> 1;
            if (roll < this.bounds[middle]) {
                high = middle;
            } else {
                low = middle + 1;
            }
        }
        return this.items.get(low);
    }
}
