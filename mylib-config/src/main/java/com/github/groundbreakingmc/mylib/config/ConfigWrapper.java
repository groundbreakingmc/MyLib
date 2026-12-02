package com.github.groundbreakingmc.mylib.config;

import com.github.groundbreakingmc.mylib.config.source.ConfigSource;

/**
 * Creates a {@link Config} or a subclass of it, usually as a constructor reference such as
 * {@code BukkitConfig::new}.
 *
 * @param <C> the config type
 */
@FunctionalInterface
public interface ConfigWrapper<C extends Config> {

    /**
     * Creates the config.
     *
     * @param source   where the values are read from
     * @param registry the serializers of custom types
     * @param location the file the values are in, for errors
     * @return the config
     */
    C wrap(ConfigSource source, SerializerRegistry registry, ConfigLocation location);
}
