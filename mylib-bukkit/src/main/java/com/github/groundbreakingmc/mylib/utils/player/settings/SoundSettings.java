package com.github.groundbreakingmc.mylib.utils.player.settings;

import lombok.Builder;
import org.bukkit.Sound;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A sound read from a config line {@code sound;volume;pitch}. Volume and pitch are 1 by default.
 */
@Builder
public class SoundSettings {
    public final Sound sound;
    @Builder.Default
    public final float volume = 1.0f;
    @Builder.Default
    public final float pitch = 1.0f;

    /**
     * Parses {@code sound;volume;pitch}, such as {@code ENTITY_PLAYER_LEVELUP;1;2}.
     *
     * @param string the line, or {@code null}
     * @return the settings, or {@code null} if the line is {@code null}
     * @throws IllegalArgumentException if the sound is unknown or a number is not valid
     */
    public static @Nullable SoundSettings fromString(@Nullable String string) {
        if (string == null) {
            return null;
        }

        final String[] params = string.split(";");
        final SoundSettingsBuilder builder = builder();
        builder.sound(Sound.valueOf(params[0].toUpperCase()));
        if (params.length > 1) {
            builder.volume(Float.parseFloat(params[1]));
        }
        if (params.length > 2) {
            builder.pitch(Float.parseFloat(params[2]));
        }

        return builder.build();
    }

    @Override
    public @NotNull String toString() {
        return this.sound.name() + ";" + this.volume + ";" + this.pitch;
    }
}
