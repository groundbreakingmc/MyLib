package com.github.groundbreakingmc.mylib.config.serializer.bukkit;

import com.github.groundbreakingmc.mylib.config.ConfigSerializer;
import com.github.groundbreakingmc.mylib.config.exception.SerializerTypeMismatchException;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Deserializes a {@link Material} from its enum name, such as {@code DIAMOND_SWORD}.
 *
 * <p>Returns {@code null} for an unknown name. Throws {@link SerializerTypeMismatchException}
 * if the raw value is not a {@link String}.
 */
public final class MaterialSerializer implements ConfigSerializer<Material> {

    public static final MaterialSerializer INSTANCE = new MaterialSerializer();

    private MaterialSerializer() {
    }

    @Override
    public @Nullable Material deserialize(@NotNull Object value, @NotNull String path) {
        if (!(value instanceof String s)) {
            throw new SerializerTypeMismatchException(path, String.class, value.getClass());
        }
        return Material.getMaterial(s);
    }
}
