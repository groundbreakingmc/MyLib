package com.github.groundbreakingmc.mylib.actions.context.impl;

import com.github.groundbreakingmc.mylib.actions.context.ActionContext;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * An action context with a player, a placeholder player and any typed values the caller puts in it.
 */
@SuppressWarnings("unused")
public final class ExtendedContext implements ActionContext {

    private final @Nullable Player player;
    private final @Nullable Player placeholderPlayer;
    private final Map<Class<?>, Object> map = new Object2ObjectOpenHashMap<>();

    /**
     * Creates a context whose player also fills the placeholders.
     *
     * @param player the player of the context, or {@code null} if there is none
     */
    public ExtendedContext(@Nullable Player player) {
        this.player = player;
        this.placeholderPlayer = player;
    }

    /**
     * Creates a context whose placeholders are filled for another player.
     *
     * @param player            the player of the context, or {@code null} if there is none
     * @param placeholderPlayer the player that fills the placeholders, or {@code null} to use {@code player}
     */
    public ExtendedContext(@Nullable Player player, @Nullable Player placeholderPlayer) {
        this.player = player;
        this.placeholderPlayer = placeholderPlayer != null
                ? placeholderPlayer
                : player;
    }

    /**
     * Stores a value that {@link #get(Class)} returns for its class, replacing the value stored before.
     *
     * @param key   the class the value is looked up by
     * @param value the value
     * @param <T>   the type of the value
     */
    public <T> void put(@NotNull Class<T> key, @NotNull T value) {
        this.map.put(key, value);
    }

    @Override
    public @Nullable Player getPlayer() {
        return this.player;
    }

    @Override
    public @Nullable Player getPlaceholderPlayer() {
        return this.placeholderPlayer;
    }

    @Override
    @SuppressWarnings("unchecked")
    public @Nullable <T> T get(@NotNull Class<T> type) {
        return (T) this.map.get(type);
    }
}
