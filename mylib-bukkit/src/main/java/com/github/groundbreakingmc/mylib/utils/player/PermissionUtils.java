package com.github.groundbreakingmc.mylib.utils.player;

import lombok.experimental.UtilityClass;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.jetbrains.annotations.NotNull;

/**
 * Reads values that permissions carry, such as limits.
 */
@UtilityClass
public final class PermissionUtils {

    /**
     * Returns the highest number in the granted permissions that start with a prefix, such as
     * {@code 5} from {@code myplugin.homes.5}. The permissions are walked once, so the numbers do
     * not have to come from a fixed list.
     *
     * @param permissible the player or another permissible
     * @param prefix      the part before the number, with its dot, in lower case as the server keeps it
     * @param def         the number if no permission carries one
     * @return the highest number, or {@code def}
     */
    public static int highestNumber(@NotNull Permissible permissible, @NotNull String prefix, int def) {
        boolean found = false;
        int highest = Integer.MIN_VALUE;
        for (final PermissionAttachmentInfo permission : permissible.getEffectivePermissions()) {
            final String name = permission.getPermission();
            if (!permission.getValue() || !name.startsWith(prefix)) continue;
            try {
                highest = Math.max(highest, Integer.parseInt(name.substring(prefix.length())));
                found = true;
            } catch (final NumberFormatException notANumber) {
                // A permission that only starts the same way, such as myplugin.homes.bypass.
            }
        }
        return found ? highest : def;
    }
}
