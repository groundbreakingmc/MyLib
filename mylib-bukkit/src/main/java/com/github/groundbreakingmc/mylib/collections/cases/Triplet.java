package com.github.groundbreakingmc.mylib.collections.cases;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A mutable holder of three values with setters. The values may be {@code null}.
 *
 * @param <L> the type of the left value
 * @param <M> the type of the middle value
 * @param <R> the type of the right value
 */
@AllArgsConstructor
@Getter
@Setter
public class Triplet<L, M, R> {

    private @Nullable L left;
    private @Nullable M middle;
    private @Nullable R right;

    @Override
    public boolean equals(@Nullable Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        final Triplet<?, ?, ?> other = (Triplet<?, ?, ?>) object;
        return this.left.equals(other.left)
                && this.middle.equals(other.middle)
                && this.right.equals(other.right);
    }

    @Override
    public @NotNull Triplet<L, M, R> clone() {
        return new Triplet<>(this.left, this.middle, this.right);
    }

    /**
     * Creates a mutable triplet of the given values.
     *
     * @param left   the left value
     * @param middle the middle value
     * @param right  the right value
     * @param <L>    the type of the left value
     * @param <M>    the type of the middle value
     * @param <R>    the type of the right value
     * @return the triplet
     */
    public static <L, M, R> @NotNull Triplet<L, M, R> of(@Nullable L left, @Nullable M middle, @Nullable R right) {
        return new Triplet<>(left, middle, right);
    }

    @Override
    public int hashCode() {
        int result = 31 * 17 + (this.left == null ? 0 : this.left.hashCode());
        result = 31 * result + (this.middle == null ? 0 : this.middle.hashCode());
        result = 31 * result + (this.right == null ? 0 : this.right.hashCode());
        return result;
    }
}
