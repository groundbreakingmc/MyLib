package com.github.groundbreakingmc.mylib.config.source;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigException;
import com.typesafe.config.ConfigValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * {@link ConfigSource} backed by Lightbend/Typesafe {@link Config} (HOCON).
 */
public final class LightbendSource implements ConfigSource {

    private final Config config;

    /**
     * Creates a source that reads from the given config.
     *
     * @param config the parsed HOCON config
     */
    public LightbendSource(@NotNull Config config) {
        this.config = config;
    }

    @Override
    public @Nullable String str(@NotNull String path) {
        try {
            return this.config.getString(path);
        } catch (final ConfigException.Missing e) {
            return null;
        }
    }

    @Override
    public @Nullable Boolean bool(@NotNull String path) {
        try {
            return this.config.getBoolean(path);
        } catch (final ConfigException.Missing e) {
            return null;
        }
    }

    @Override
    public @Nullable Integer integer(@NotNull String path) {
        try {
            return this.config.getInt(path);
        } catch (final ConfigException.Missing e) {
            return null;
        }
    }

    @Override
    public @Nullable Long lng(@NotNull String path) {
        try {
            return this.config.getLong(path);
        } catch (final ConfigException.Missing e) {
            return null;
        }
    }

    @Override
    public @Nullable Double decimal(@NotNull String path) {
        try {
            return this.config.getDouble(path);
        } catch (final ConfigException.Missing e) {
            return null;
        }
    }

    @Override
    public @Nullable List<?> list(@NotNull String path) {
        try {
            return this.config.getAnyRefList(path);
        } catch (final ConfigException.Missing e) {
            return null;
        }
    }

    @Override
    public @Nullable Map<String, ?> map(@NotNull String path) {
        try {
            return this.config.getConfig(path).root().unwrapped();
        } catch (final ConfigException.Missing e) {
            return null;
        }
    }

    @Override
    public @Nullable ConfigSource section(@NotNull String path) {
        try {
            return new LightbendSource(this.config.getConfig(path));
        } catch (final ConfigException.Missing e) {
            return null;
        }
    }

    @Override
    public @Nullable Object raw(@NotNull String path) {
        try {
            return this.config.getAnyRef(path);
        } catch (final ConfigException.Missing e) {
            return null;
        }
    }

    @Override
    public @NotNull Set<String> keys(boolean deep) {
        if (deep) {
            final Set<String> result = new LinkedHashSet<>();
            for (final Map.Entry<String, ConfigValue> e : this.config.entrySet()) result.add(e.getKey());
            return result;
        }
        return this.config.root().keySet();
    }
}
