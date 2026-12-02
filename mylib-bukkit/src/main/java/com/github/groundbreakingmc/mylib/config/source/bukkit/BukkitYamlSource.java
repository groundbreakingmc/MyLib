package com.github.groundbreakingmc.mylib.config.source.bukkit;

import com.github.groundbreakingmc.mylib.config.source.ConfigSource;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * {@link ConfigSource} backed by Bukkit's {@link FileConfiguration} (SnakeYAML).
 */
public final class BukkitYamlSource implements ConfigSource {

    private final ConfigurationSection section;

    public BukkitYamlSource(FileConfiguration config) {
        this.section = config;
    }

    private BukkitYamlSource(ConfigurationSection section) {
        this.section = section;
    }

    /**
     * Loads the file with Bukkit's built-in YAML, which needs no extra libraries.
     * Fits {@code ConfigFactory.Builder#backend} as {@code BukkitYamlSource::load}.
     *
     * @param file the YAML file
     * @return the source over the loaded file
     * @throws IOException if the file is missing, cannot be read or is not valid YAML
     */
    public static BukkitYamlSource load(File file) throws IOException {
        try (final Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            return load(reader);
        }
    }

    /**
     * Loads YAML from a reader, such as one over a file in the jar.
     *
     * @param reader the YAML, closed by the caller
     * @return the source over the loaded YAML
     * @throws IOException if the reader fails or the text is not valid YAML
     */
    public static BukkitYamlSource load(Reader reader) throws IOException {
        final YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.load(reader);
        } catch (InvalidConfigurationException e) {
            throw new IOException("Not valid YAML: " + e.getMessage(), e);
        }
        return new BukkitYamlSource(yaml);
    }

    @Override
    public @Nullable String str(String path) {
        final Object val = this.section.get(path);
        return val instanceof String str ? str : null;
    }

    @Override
    public @Nullable Boolean bool(String path) {
        final Object val = this.section.get(path);
        return val instanceof Boolean bool ? bool : null;
    }

    @Override
    public @Nullable Integer integer(String path) {
        final Object val = this.section.get(path);
        return val instanceof Number numb ? numb.intValue() : null;
    }

    @Override
    public @Nullable Long lng(String path) {
        final Object val = this.section.get(path);
        return val instanceof Number numb ? numb.longValue() : null;
    }

    @Override
    public @Nullable Double decimal(String path) {
        final Object val = this.section.get(path);
        return val instanceof Number numb ? numb.doubleValue() : null;
    }

    @Override
    public @Nullable List<?> list(String path) {
        final Object val = this.section.get(path);
        return val instanceof List<?> list ? list : null;
    }

    @Override
    public @Nullable Map<String, ?> map(String path) {
        final ConfigurationSection section = this.section.getConfigurationSection(path);
        return section != null ? section.getValues(false) : null;
    }

    @Override
    public @Nullable ConfigSource section(String path) {
        final ConfigurationSection section = this.section.getConfigurationSection(path);
        return section != null ? new BukkitYamlSource(section) : null;
    }

    @Override
    public @Nullable Object raw(String path) {
        return this.section.get(path);
    }

    @Override
    public Set<String> keys(boolean deep) {
        return this.section.getKeys(deep);
    }
}
