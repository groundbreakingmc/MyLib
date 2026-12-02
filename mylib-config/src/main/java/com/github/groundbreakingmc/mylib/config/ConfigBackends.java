package com.github.groundbreakingmc.mylib.config;

import com.github.groundbreakingmc.mylib.config.source.ConfigSource;
import com.github.groundbreakingmc.mylib.config.source.ConfigurateSource;
import com.github.groundbreakingmc.mylib.config.source.LightbendSource;
import com.typesafe.config.ConfigFactory;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.hocon.HoconConfigurationLoader;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.File;

/**
 * Built-in {@link ConfigBackend} implementations.
 * Each returns a {@link com.github.groundbreakingmc.mylib.config.source.ConfigSource};
 * the wrapping into a {@link Config} is done by {@link com.github.groundbreakingmc.mylib.config.ConfigFactory}.
 *
 * <p>Bukkit's own YAML comes with mylib-bukkit: {@code BukkitYamlSource::load}.
 */
public final class ConfigBackends {

    // The libraries are optional, so the code that uses one is in a class of its own, which the
    // lambda loads when a file is read. A method reference would load it together with this class.

    /**
     * Configurate YAML. Requires {@code configurate-yaml}.
     */
    public static final ConfigBackend CONFIGURATE_YAML = file -> ConfigurateYaml.load(file);

    /**
     * Configurate HOCON. Requires {@code configurate-hocon}.
     */
    public static final ConfigBackend CONFIGURATE_HOCON = file -> ConfigurateHocon.load(file);

    /**
     * Lightbend/Typesafe Config HOCON. Requires {@code config}.
     */
    public static final ConfigBackend LIGHTBEND_HOCON = file -> LightbendHocon.load(file);

    private ConfigBackends() {
    }

    private static final class ConfigurateYaml {

        static ConfigSource load(File file) {
            try {
                return new ConfigurateSource(YamlConfigurationLoader.builder().file(file).build().load());
            } catch (ConfigurateException e) {
                throw new RuntimeException("Failed to load " + file.getName(), e);
            }
        }
    }

    private static final class ConfigurateHocon {

        static ConfigSource load(File file) {
            try {
                return new ConfigurateSource(HoconConfigurationLoader.builder().file(file).build().load());
            } catch (ConfigurateException e) {
                throw new RuntimeException("Failed to load " + file.getName(), e);
            }
        }
    }

    private static final class LightbendHocon {

        static ConfigSource load(File file) {
            return new LightbendSource(ConfigFactory.parseFile(file).resolve());
        }
    }
}
