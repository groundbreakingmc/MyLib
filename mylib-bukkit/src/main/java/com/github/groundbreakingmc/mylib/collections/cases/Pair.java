package com.github.groundbreakingmc.mylib.collections.cases;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A mutable holder of two values with setters. The values may be {@code null}.
 *
 * @param <L> the type of the left value
 * @param <R> the type of the right value
 */
@AllArgsConstructor
@Getter
@Setter
public class Pair<L, R> {

    private @Nullable L left;
    private @Nullable R right;

    @Override
    public boolean equals(@Nullable Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        final Pair<?, ?> other = (Pair<?, ?>) object;
        return this.left.equals(other.left)
                && this.right.equals(other.right);
    }

    @Override
    public @NotNull Pair<L, R> clone() {
        return new Pair<>(this.left, this.right);
    }

    /**
     * Creates a mutable pair of the given values.
     *
     * @param left  the left value
     * @param right the right value
     * @param <L>   the type of the left value
     * @param <R>   the type of the right value
     * @return the pair
     */
    public static <L, R> @NotNull Pair<L, R> of(@Nullable L left, @Nullable R right) {
        return new Pair<>(left, right);
    }

    @Override
    public int hashCode() {
        int result = 31 * 17 + (this.left == null ? 0 : this.left.hashCode());
        result = 31 * result + (this.right == null ? 0 : this.right.hashCode());
        return result;
    }
}
