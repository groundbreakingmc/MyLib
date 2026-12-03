package com.github.groundbreakingmc.mylib.utils.skull;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import lombok.experimental.UtilityClass;
import org.bukkit.block.Skull;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.util.UUID;

/**
 * Sets the skin of placed player heads.
 */
@UtilityClass
public final class SkullUtils {

    /**
     * Sets the skin of a placed head from a texture value.
     *
     * @param texture the Base64 value of the {@code textures} property
     * @param skull   the head
     */
    public static void setSkin(@NotNull String texture, @NotNull Skull skull) {
        final GameProfile gameProfile = new GameProfile(UUID.randomUUID(), "");
        gameProfile.getProperties().put("textures", new Property("textures", texture));
        setSkin(gameProfile, skull);
    }

    /**
     * Sets the profile of a placed head, which carries its skin, and updates the block. A failure is
     * printed and the head keeps its skin.
     *
     * @param texture the profile with the {@code textures} property
     * @param skull   the head
     */
    public static void setSkin(@NotNull GameProfile texture, @NotNull Skull skull) {
        try {
            final Field field = skull.getClass().getDeclaredField("profile");
            field.setAccessible(true);
            field.set(skull, texture);
        } catch (final NoSuchFieldException | IllegalAccessException ex) {
            ex.printStackTrace();
        }

        skull.update();
    }
}
