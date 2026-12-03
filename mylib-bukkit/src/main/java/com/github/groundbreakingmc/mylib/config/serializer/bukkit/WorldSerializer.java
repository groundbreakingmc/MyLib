package com.github.groundbreakingmc.mylib.config.serializer.bukkit;

import com.github.groundbreakingmc.mylib.config.ConfigSerializer;
import com.github.groundbreakingmc.mylib.config.exception.SerializerTypeMismatchException;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Deserializes a loaded {@link World} from its name.
 *
 * <p>Returns {@code null} if no world with that name is loaded. Throws
 * {@link SerializerTypeMismatchException} if the raw value is not a {@link String}.
 */
public final class WorldSerializer implements ConfigSerializer<World> {

    public static final WorldSerializer INSTANCE = new WorldSerializer();

    private WorldSerializer() {
    }

    @Override
    public @Nullable World deserialize(@NotNull Object value, @NotNull String path) {
        if (!(value instanceof String s)) {
            throw new SerializerTypeMismatchException(path, String.class, value.getClass());
        }
        return Bukkit.getWorld(s);
    }
}
