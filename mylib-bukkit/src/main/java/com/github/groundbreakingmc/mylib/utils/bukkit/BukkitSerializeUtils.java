package com.github.groundbreakingmc.mylib.utils.bukkit;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

/**
 * Converts Bukkit objects to plain strings and back.
 */
@UtilityClass @SuppressWarnings("unused")
public final class BukkitSerializeUtils {

    /**
     * Writes a location as {@code world;x;y;z;yaw;pitch}.
     *
     * @param location the location; its world must be set
     * @return the location string
     */
    public static @NotNull String locationToString(@NotNull Location location) {
        return location.getWorld().getName() + ";" +
                location.getX() + ";" +
                location.getY() + ";" +
                location.getZ() + ";" +
                location.getYaw() + ";" +
                location.getPitch();
    }

    /**
     * Reads a location written as {@code world;x;y;z}, optionally followed by {@code ;yaw;pitch}.
     *
     * @param string the location string
     * @return the location; its world is {@code null} if no world with that name is loaded
     * @throws NumberFormatException          if a coordinate is not a number
     * @throws ArrayIndexOutOfBoundsException if the string has fewer than four parts
     */
    public static @NotNull Location locationFromString(@NotNull String string) {
        final String[] params = string.split(";");
        return new Location(
                Bukkit.getWorld(params[0]),
                Double.parseDouble(params[1]), // x
                Double.parseDouble(params[2]), // y
                Double.parseDouble(params[3]), // z
                params.length > 4 ? Float.parseFloat(params[4]) : 0, // yaw
                params.length > 5 ? Float.parseFloat(params[5]) : 0 // pitch
        );
    }
}
