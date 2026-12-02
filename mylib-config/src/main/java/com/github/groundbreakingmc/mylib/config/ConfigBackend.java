package com.github.groundbreakingmc.mylib.config;

import com.github.groundbreakingmc.mylib.config.source.ConfigSource;

import java.io.File;
import java.io.IOException;

/**
 * Loads a {@link ConfigSource} from a file.
 * <p>
 * The source is the backend concern — <em>how</em> to read data.
 * Wrapping it in a {@link Config} (platform concern — <em>what API</em> to expose)
 * is done by {@link ConfigFactory}.
 */
@FunctionalInterface
public interface ConfigBackend {

    /**
     * Loads a file.
     *
     * @param file the file, which exists
     * @return the loaded values
     * @throws IOException if the file cannot be read or parsed; the message says what is wrong
     */
    ConfigSource load(File file) throws IOException;
}
