package com.github.groundbreakingmc.mylib.config.serializer.bukkit;

import com.github.groundbreakingmc.mylib.config.ConfigSerializer;
import com.github.groundbreakingmc.mylib.config.exception.SerializerTypeMismatchException;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Deserializes a {@link PotionEffectType} from its name, such as {@code SPEED}.
 *
 * <p>Returns {@code null} for an unknown name. Throws {@link SerializerTypeMismatchException}
 * if the raw value is not a {@link String}.
 */
public final class PotionEffectTypeSerializer implements ConfigSerializer<PotionEffectType> {

    public static final PotionEffectTypeSerializer INSTANCE = new PotionEffectTypeSerializer();

    private PotionEffectTypeSerializer() {
    }

    @Override
    @SuppressWarnings("deprecation")
    public @Nullable PotionEffectType deserialize(@NotNull Object value, @NotNull String path) {
        if (!(value instanceof String s)) {
            throw new SerializerTypeMismatchException(path, String.class, value.getClass());
        }
        return PotionEffectType.getByName(s);
    }
}
