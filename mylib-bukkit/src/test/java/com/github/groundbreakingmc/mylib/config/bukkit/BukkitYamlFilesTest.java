package com.github.groundbreakingmc.mylib.config.bukkit;

import com.github.groundbreakingmc.mylib.config.Config;
import com.github.groundbreakingmc.mylib.config.exception.ConfigException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class BukkitYamlFilesTest {

    private static final Map<String, String> JAR = Map.of(
            "config.yml", "cooldown: 5\nadded: true\nconfig-version: 2.0\n",
            "messages/en.yml", "hello: 'Hi'\nconfig-version: 1.0\n",
            "channels/local.yml", "range: 100\n",
            "channels/global.yml", "range: -1\n"
    );

    @TempDir
    Path folder;
    private BukkitYamlFiles files;

    @BeforeEach
    void setUp() {
        this.files = new BukkitYamlFiles(this.folder.toFile(), path -> JAR.containsKey(path)
                ? new ByteArrayInputStream(JAR.get(path).getBytes(StandardCharsets.UTF_8)) : null);
    }

    @Test
    void createsMissingFilesInSubfoldersToo() {
        assertEquals("Hi", this.files.load("messages/en.yml", 1.0).findStr("hello"));
        assertTrue(Files.isRegularFile(this.folder.resolve("messages/en.yml")));
    }

    @Test
    void updatesAnOutdatedFile() throws IOException {
        Files.writeString(this.folder.resolve("config.yml"), "cooldown: 1\nconfig-version: 1.0\n");
        final Config config = this.files.load("config.yml", 2.0);
        assertEquals(1, config.findInt("cooldown"));
        assertTrue(config.findBool("added"));
    }

    @Test
    void aFolderGetsTheDefaultsOnlyOnce() throws IOException {
        final List<String> defaults = List.of("local.yml", "global.yml");
        assertEquals(Set.of("global.yml", "local.yml"), this.files.folder("channels", defaults).keySet());

        Files.delete(this.folder.resolve("channels/global.yml"));
        Files.writeString(this.folder.resolve("channels/own.yml"), "range: 5\n");
        final Map<String, Config> channels = this.files.folder("channels", defaults);
        assertEquals(List.of("local.yml", "own.yml"), List.copyOf(channels.keySet()));
        assertEquals(5, channels.get("own.yml").findInt("range"));
    }

    @Test
    void errorsNameTheFileWithItsFolder() throws IOException {
        Files.createDirectories(this.folder.resolve("channels"));
        Files.writeString(this.folder.resolve("channels/own.yml"), "range: [");
        final ConfigException failure = assertThrows(ConfigException.class, () -> this.files.folder("channels", List.of()));
        assertTrue(failure.getMessage().startsWith("channels/own.yml: "), failure.getMessage());
    }
}
