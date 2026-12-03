package com.github.groundbreakingmc.mylib.collections.cases;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A immutable holder of three values. The values may be {@code null}.
 *
 * @param <L> the type of the left value
 * @param <M> the type of the middle value
 * @param <R> the type of the right value
 */
@RequiredArgsConstructor
@Getter
public class ImmutableTriplet<L, M, R> {

    private final @Nullable L left;
    private final @Nullable M middle;
    private final @Nullable R right;

    @Override
    public boolean equals(@Nullable Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        final ImmutableTriplet<?, ?, ?> other = (ImmutableTriplet<?, ?, ?>) object;
        return this.left.equals(other.left)
                && this.middle.equals(other.middle)
                && this.right.equals(other.right);
    }

    @Override
    public @NotNull ImmutableTriplet<L, M, R> clone() {
        return new ImmutableTriplet<>(this.left, this.middle, this.right);
    }

    /**
     * Creates a immutable triplet of the given values.
     *
     * @param left   the left value
     * @param middle the middle value
     * @param right  the right value
     * @param <L>    the type of the left value
     * @param <M>    the type of the middle value
     * @param <R>    the type of the right value
     * @return the triplet
     */
    public static <L, M, R> @NotNull ImmutableTriplet<L, M, R> of(@Nullable L left, @Nullable M middle, @Nullable R right) {
        return new ImmutableTriplet<>(left, middle, right);
    }

    @Override
    public int hashCode() {
        int result = 31 * 17 + (this.left == null ? 0 : this.left.hashCode());
        result = 31 * result + (this.middle == null ? 0 : this.middle.hashCode());
        result = 31 * result + (this.right == null ? 0 : this.right.hashCode());
        return result;
    }
}
