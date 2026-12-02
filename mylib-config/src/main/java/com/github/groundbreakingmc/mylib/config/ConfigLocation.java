package com.github.groundbreakingmc.mylib.config;

import org.jetbrains.annotations.NotNull;

/**
 * Where a config or a section of it is, for errors.
 *
 * @param fileName the file, such as {@code messages/en.yml}
 * @param path     the section inside the file, or an empty string for the whole file
 */
public record ConfigLocation(@NotNull String fileName, @NotNull String path) {

    /**
     * Returns the location of something in this section.
     *
     * @param child the path inside this section
     * @return the location with the full path
     */
    public @NotNull ConfigLocation at(@NotNull String child) {
        if (this.path.isEmpty()) return new ConfigLocation(this.fileName, child);
        if (child.isEmpty()) return this;
        return new ConfigLocation(this.fileName, this.path + '.' + child);
    }
}
