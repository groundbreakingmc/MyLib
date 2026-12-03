package com.github.groundbreakingmc.mylib.collections.cases;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A immutable holder of two values. The values may be {@code null}.
 *
 * @param <L> the type of the left value
 * @param <R> the type of the right value
 */
@RequiredArgsConstructor
@Getter
public class ImmutablePair<L, R> {

    private final @Nullable L left;
    private final @Nullable R right;

    @Override
    public boolean equals(@Nullable Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        final ImmutablePair<?, ?> other = (ImmutablePair<?, ?>) object;
        return this.left.equals(other.left)
                && this.right.equals(other.right);
    }

    @Override
    public @NotNull ImmutablePair<L, R> clone() {
        return new ImmutablePair<>(this.left, this.right);
    }

    /**
     * Creates a immutable pair of the given values.
     *
     * @param left  the left value
     * @param right the right value
     * @param <L>   the type of the left value
     * @param <R>   the type of the right value
     * @return the pair
     */
    public static <L, R> @NotNull ImmutablePair<L, R> of(@Nullable L left, @Nullable R right) {
        return new ImmutablePair<>(left, right);
    }

    @Override
    public int hashCode() {
        int result = 31 * 17 + (this.left == null ? 0 : this.left.hashCode());
        result = 31 * result + (this.right == null ? 0 : this.right.hashCode());
        return result;
    }
}
