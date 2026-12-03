package com.github.groundbreakingmc.mylib.utils.skull;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Skull;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

/**
 * Makes player heads from a value written in a config: a player's UUID, with or without dashes,
 * a player's name, or the base64 textures value of a profile.
 */
@UtilityClass
public final class SkullUtils {

    private static final int MAX_NAME_LENGTH = 16;

    /**
     * Makes the profile a head value names.
     *
     * <p>A profile made from textures gets a UUID derived from them, so that heads with the same
     * textures stack.
     *
     * @param value a UUID, a player name or a textures value
     * @return the profile, or {@code null} if the value is none of them
     */
    public static @Nullable PlayerProfile profile(@NotNull String value) {
        final UUID id = uuid(value);
        if (id != null) return Bukkit.createProfile(id);

        if (value.length() <= MAX_NAME_LENGTH) {
            return isName(value) ? Bukkit.createProfile(value) : null;
        }

        if (!isTextures(value)) return null;
        final PlayerProfile profile = Bukkit.createProfile(UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8)));
        profile.setProperty(new ProfileProperty("textures", value));
        return profile;
    }

    /**
     * Makes a player head item.
     *
     * @param profile the profile whose skin the head shows
     * @return the item
     */
    public static @NotNull ItemStack item(@NotNull PlayerProfile profile) {
        final ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        item.editMeta(SkullMeta.class, meta -> meta.setPlayerProfile(profile));
        return item;
    }

    /**
     * Sets the skin of a placed head and updates the block.
     *
     * @param skull   the head's block state
     * @param profile the profile whose skin the head shows
     */
    public static void setProfile(@NotNull Skull skull, @NotNull PlayerProfile profile) {
        skull.setPlayerProfile(profile);
        skull.update(false, false);
    }

    private static @Nullable UUID uuid(@NotNull String value) {
        final int length = value.length();
        if (length != 32 && length != 36) return null;
        for (int index = 0; index < length; index++) {
            final char character = value.charAt(index);
            final boolean dash = length == 36 && (index == 8 || index == 13 || index == 18 || index == 23);
            if (dash ? character != '-' : Character.digit(character, 16) == -1) return null;
        }
        final String hex = length == 32 ? value : value.replace("-", "");
        return new UUID(Long.parseUnsignedLong(hex.substring(0, 16), 16),
                Long.parseUnsignedLong(hex.substring(16), 16));
    }

    private static boolean isName(@NotNull String value) {
        if (value.isEmpty()) return false;
        for (int index = 0; index < value.length(); index++) {
            final char character = value.charAt(index);
            if (character <= ' ' || character >= 127) return false;
        }
        return true;
    }

    private static boolean isTextures(@NotNull String value) {
        try {
            final byte[] decoded = Base64.getDecoder().decode(value);
            return decoded.length > 0 && decoded[0] == '{';
        } catch (final IllegalArgumentException notBase64) {
            return false;
        }
    }
}
