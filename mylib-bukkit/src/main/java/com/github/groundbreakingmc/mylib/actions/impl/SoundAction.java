package com.github.groundbreakingmc.mylib.actions.impl;

import com.github.groundbreakingmc.mylib.actions.Action;
import com.github.groundbreakingmc.mylib.actions.context.ActionContext;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.entity.Player;
import org.intellij.lang.annotations.Subst;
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
        final String[] params = raw.split(";");
        if (params.length == 0 || params[0].isEmpty()) {
            throw new IllegalArgumentException("Sound name is missing");
        }
        @Subst("minecraft:entity.experience_orb.pickup") final String name = params[0].toLowerCase();
        final float volume = params.length > 1 ? Float.parseFloat(params[1]) : 1f;
        final float pitch = params.length > 2 ? Float.parseFloat(params[2]) : 1f;
        final Sound.Source source = params.length > 3 ? Sound.Source.valueOf(params[3]) : Sound.Source.MASTER;

        this.sound = Sound.sound(Key.key(name), source, volume, pitch);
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
        return this.sound.name().asString() + ";"
                + this.sound.volume() + ";"
                + this.sound.pitch() + ";"
                + this.sound.source();
    }
}
