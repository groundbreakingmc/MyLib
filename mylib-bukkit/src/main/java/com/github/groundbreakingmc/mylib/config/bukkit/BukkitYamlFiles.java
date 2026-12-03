package com.github.groundbreakingmc.mylib.config.bukkit;

import com.github.groundbreakingmc.mylib.config.Config;
import com.github.groundbreakingmc.mylib.config.ConfigFactory;
import com.github.groundbreakingmc.mylib.config.source.bukkit.BukkitYamlSource;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * The YAML files of a plugin, read with Bukkit's YAML. A missing file is created from the jar. A
 * file whose {@code config-version} differs from the jar's is backed up and updated with
 * {@link BukkitYamlUpdater}. A file that is not valid YAML stops the loading and is left as it is.
 *
 * <pre>{@code
 * BukkitYamlFiles files = new BukkitYamlFiles(plugin);
 * Config config = files.load("config.yml", 1.0);
 * Map<String, Config> channels = files.folder("channels", List.of("global.yml", "local.yml"));
 * }</pre>
 */
public final class BukkitYamlFiles {

    private static final String VERSION_PATH = "config-version";

    private final File folder;
    private final Function<String, InputStream> resources;

    /**
     * Creates the access to a plugin's files.
     *
     * @param plugin the plugin whose folder and jar hold the files
     */
    public BukkitYamlFiles(@NotNull Plugin plugin) {
        this(plugin.getDataFolder(), plugin::getResource);
    }

    /**
     * Creates the access to files whose defaults are elsewhere in the jar, such as in a folder for
     * each language.
     *
     * @param folder    the folder that holds the files
     * @param resources returns the default of a file by its path inside the folder, or {@code null}
     *                  if it has none
     */
    public BukkitYamlFiles(@NotNull File folder, @NotNull Function<String, InputStream> resources) {
        this.folder = folder;
        this.resources = resources;
    }

    /**
     * Loads a file, created from the jar or updated first if needed.
     *
     * @param path    the path inside the folder, such as {@code messages/en.yml}
     * @param version the version the jar's file has
     * @return the loaded file
     * @throws com.github.groundbreakingmc.mylib.config.exception.ConfigException if the file is not valid YAML
     */
    public @NotNull Config load(@NotNull String path, double version) {
        return this.load(path, version, Set.of());
    }

    /**
     * Loads a file, created from the jar or updated first if needed.
     *
     * @param path        the path inside the folder, such as {@code formats.yml}
     * @param version     the version the jar's file has
     * @param userEntries the sections whose entries are the user's, so an update does not bring back
     *                    the ones they removed; see {@link BukkitYamlUpdater}
     * @return the loaded file
     * @throws com.github.groundbreakingmc.mylib.config.exception.ConfigException if the file is not valid YAML
     */
    public @NotNull Config load(@NotNull String path, double version, @NotNull Set<String> userEntries) {
        return ConfigFactory.of(this.folder, path, this.resources)
                .version(version)
                .updater(new BukkitYamlUpdater(VERSION_PATH, userEntries))
                .backend(BukkitYamlSource::load)
                .load();
    }

    /**
     * Loads a file as it is, such as one the server owner added. It must exist.
     *
     * @param path the path inside the folder
     * @return the loaded file
     * @throws com.github.groundbreakingmc.mylib.config.exception.ConfigException if the file is not valid YAML
     */
    public @NotNull Config loadExisting(@NotNull String path) {
        return ConfigFactory.of(this.folder, path).backend(BukkitYamlSource::load).load();
    }

    /**
     * Loads every {@code .yml} file of a folder the server owner fills. A missing folder is created
     * with the jar's files first; afterwards a file the owner removed does not come back.
     *
     * @param path     the folder inside the plugin folder, such as {@code channels}
     * @param defaults the names of the jar's files in it
     * @return each file by its name, such as {@code local.yml}, in name order
     * @throws com.github.groundbreakingmc.mylib.config.exception.ConfigException if a file is not valid YAML
     */
    public @NotNull Map<String, Config> folder(@NotNull String path, @NotNull List<String> defaults) {
        final File directory = new File(this.folder, path);
        if (!directory.isDirectory()) {
            for (final String name : defaults) {
                this.create(path + '/' + name);
            }
        }
        final Map<String, Config> files = new LinkedHashMap<>();
        final String[] names = directory.list((parent, name) -> name.endsWith(".yml"));
        if (names == null) return files;
        Arrays.sort(names);
        for (final String name : names) {
            files.put(name, this.loadExisting(path + '/' + name));
        }
        return files;
    }

    /**
     * Creates a file from the jar, or does nothing if it exists.
     *
     * @param path the path inside the folder
     */
    public void create(@NotNull String path) {
        final File file = new File(this.folder, path);
        if (file.exists()) return;
        try (final InputStream in = this.resources.apply(path)) {
            if (in == null) throw new IllegalArgumentException("Resource not found in jar: " + path);
            Files.createDirectories(file.toPath().getParent());
            Files.copy(in, file.toPath());
        } catch (final IOException e) {
            throw new UncheckedIOException("Failed to create " + path, e);
        }
    }
}
