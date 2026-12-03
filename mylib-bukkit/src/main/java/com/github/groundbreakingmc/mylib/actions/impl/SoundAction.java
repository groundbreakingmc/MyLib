package com.github.groundbreakingmc.mylib.actions.impl;

import com.github.groundbreakingmc.mylib.actions.Action;
import com.github.groundbreakingmc.mylib.actions.context.ActionContext;
import com.github.groundbreakingmc.mylib.utils.sound.Sounds;
import net.kyori.adventure.sound.Sound;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Plays a sound to the player of the context.
 *
 * @param <C> the type of context the action runs with
 */
@SuppressWarnings("unused")
public final class SoundAction<C extends ActionContext> implements Action<C> {

    private final Sound sound;

    /**
     * Creates an action from its value as the config has it.
     *
     * @param raw the sound written as {@code key;volume;pitch;source}
     * @throws IllegalArgumentException if the value is not a valid sound
     */
    public SoundAction(@NotNull String raw) {
        final Sound sound = Sounds.parse(raw);
        if (sound == null) {
            throw new IllegalArgumentException("Must be key;volume;pitch;source, got '" + raw + "'");
        }
        this.sound = sound;
    }

    /**
     * Creates an action that plays the given sound.
     *
     * @param sound the sound to play
     */
    public SoundAction(@NotNull Sound sound) {
        this.sound = sound;
    }

    @Override
    public void execute(@NotNull C context) {
        final Player player = context.getPlayer();
        if (player != null) {
            player.playSound(this.sound);
        }
    }

    @Override
    public @NotNull String prefix() {
        return "sound";
    }

    @Override
    public @NotNull String rawValue() {
        return Sounds.write(this.sound);
    }
}
