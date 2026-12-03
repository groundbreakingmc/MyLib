package com.github.groundbreakingmc.mylib.utils.sound;

import com.github.groundbreakingmc.mylib.config.Config;
import com.github.groundbreakingmc.mylib.config.exception.ConfigException;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Reads and writes sounds as {@code key;volume;pitch;source}, for example
 * {@code block.note_block.pling;1.0;1.2}. Volume, pitch and source are optional; the key may name
 * a sound of a resource pack.
 */
public final class Sounds {

    private Sounds() {
    }

    /**
     * Reads a sound from a config. An empty value turns the sound off.
     *
     * @param config the file or section
     * @param path   where the sound is
     * @return the sound, or {@code null} when it is off or missing
     * @throws ConfigException if the value is malformed
     */
    public static @Nullable Sound read(@NotNull Config config, @NotNull String path) {
        final String raw = config.strOr(path, "");
        if (raw.isBlank()) return null;
        final Sound sound = parse(raw);
        if (sound == null) {
            throw config.error(path, "must be key;volume;pitch such as block.note_block.pling;1.0;1.0, got '" + raw + "'");
        }
        return sound;
    }

    /**
     * Parses a sound.
     *
     * @param raw the value
     * @return the sound, or {@code null} if the value is malformed
     */
    public static @Nullable Sound parse(@NotNull String raw) {
        final String[] parts = raw.trim().split(";");
        if (parts.length > 4) return null;
        try {
            final Key key = Key.key(parts[0].trim().toLowerCase(Locale.ROOT));
            final float volume = parts.length > 1 ? Float.parseFloat(parts[1].trim()) : 1.0f;
            final float pitch = parts.length > 2 ? Float.parseFloat(parts[2].trim()) : 1.0f;
            final Sound.Source source = parts.length > 3
                    ? Sound.Source.NAMES.value(parts[3].trim().toLowerCase(Locale.ROOT))
                    : Sound.Source.MASTER;
            if (!Float.isFinite(volume) || !Float.isFinite(pitch) || volume < 0 || pitch < 0 || source == null) {
                return null;
            }
            return Sound.sound(key, source, volume, pitch);
        } catch (final InvalidKeyException | NumberFormatException e) {
            return null;
        }
    }

    /**
     * Writes a sound the way {@link #parse(String)} reads it.
     *
     * @param sound the sound
     * @return the value
     */
    public static @NotNull String write(@NotNull Sound sound) {
        return sound.name().asString() + ";" + sound.volume() + ";" + sound.pitch() + ";"
                + Sound.Source.NAMES.key(sound.source());
    }
}
