package com.github.groundbreakingmc.mylib.utils.bukkit;

import lombok.experimental.UtilityClass;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

/**
 * Converts objects to bytes and back with Bukkit's object streams, which also handle
 * {@link org.bukkit.configuration.serialization.ConfigurationSerializable} objects such as items.
 */
@UtilityClass
@SuppressWarnings("unused")
public class BukkitObjectSerializerUtil {

    /**
     * Writes an object to a byte array.
     *
     * @param object the object to write
     * @param <T>    the object type
     * @return the serialized bytes
     * @throws RuntimeException if the object cannot be written
     */
    public static <T> byte @NotNull [] serialize(@NotNull T object) {
        try (final ByteArrayOutputStream byteOutputStream = new ByteArrayOutputStream();
             final ObjectOutputStream outputStream = new BukkitObjectOutputStream(byteOutputStream)) {
            outputStream.writeObject(object);
            return byteOutputStream.toByteArray();
        } catch (final IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Reads an object written by {@link #serialize(Object)}.
     * The result is cast to {@code T} without a check.
     *
     * @param blob  the serialized bytes
     * @param clazz the expected object type
     * @param <T>   the object type
     * @return the read object
     * @throws RuntimeException if the bytes cannot be read or name an unknown class
     */
    @SuppressWarnings("unchecked")
    public static <T> @NotNull T deserialize(byte @NotNull [] blob, @NotNull Class<T> clazz) {
        try (final ByteArrayInputStream byteIn = new ByteArrayInputStream(blob);
             final BukkitObjectInputStream in = new BukkitObjectInputStream(byteIn)) {
            return (T) in.readObject();
        } catch (final IOException | ClassNotFoundException ex) {
            throw new RuntimeException(ex);
        }
    }
}
