package com.github.groundbreakingmc.mylib.config.source.bukkit;

import com.github.groundbreakingmc.mylib.config.ConfigFactory;
import com.github.groundbreakingmc.mylib.config.exception.ConfigException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class BukkitYamlSourceTest {

    private static final String BROKEN = "text: \"a \\[ b\"\n";

    @TempDir
    Path folder;

    @Test
    void aBrokenFileStopsLoadingAndStaysAsItIs() throws IOException {
        final Path file = this.folder.resolve("config.yml");
        Files.writeString(file, BROKEN);
        final ConfigException failure = assertThrows(ConfigException.class, () -> ConfigFactory
                .of(this.folder.toFile(), "config.yml", name -> new ByteArrayInputStream("config-version: 1.0".getBytes()))
                .version(1.0)
                .backend(BukkitYamlSource::load)
                .load());

        assertTrue(failure.getMessage().startsWith("config.yml: cannot be loaded: Not valid YAML"), failure.getMessage());
        assertEquals(BROKEN, Files.readString(file));
        assertArrayEquals(new String[]{"config.yml"}, this.folder.toFile().list());
    }

    @Test
    void aValidFileLoads() throws IOException {
        final Path file = this.folder.resolve("config.yml");
        Files.writeString(file, "text: 'привет'\n");
        assertEquals("привет", BukkitYamlSource.load(file.toFile()).str("text"));
    }
}
