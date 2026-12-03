package com.github.groundbreakingmc.mylib.config.serializer.bukkit;

import com.github.groundbreakingmc.mylib.config.ConfigSerializer;
import com.github.groundbreakingmc.mylib.config.exception.SerializerTypeMismatchException;
import org.bukkit.Sound;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Deserializes a {@link Sound} from its enum name, such as {@code ENTITY_PLAYER_LEVELUP}.
 *
 * <p>Returns {@code null} for an unknown name. Throws {@link SerializerTypeMismatchException}
 * if the raw value is not a {@link String}.
 */
public final class SoundSerializer implements ConfigSerializer<Sound> {

    public static final SoundSerializer INSTANCE = new SoundSerializer();

    private SoundSerializer() {
    }

    @Override
    public @Nullable Sound deserialize(@NotNull Object value, @NotNull String path) {
        if (!(value instanceof String s)) {
            throw new SerializerTypeMismatchException(path, String.class, value.getClass());
        }
        try {
            return Sound.valueOf(s);
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }
}
