package com.github.groundbreakingmc.mylib.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

final class ConfigFactoryTest {

    private static final ConfigBackend EMPTY = file -> new MapConfigSource(Map.of());

    @TempDir
    Path folder;

    private static InputStream resource(String name) {
        return name.equals("messages/en.yml") ? new ByteArrayInputStream("default".getBytes()) : null;
    }

    @Test
    void defaultsAreFoundBySubfolder() throws IOException {
        ConfigFactory.of(this.folder.toFile(), "messages/en.yml", ConfigFactoryTest::resource).backend(EMPTY).load();
        assertEquals("default", Files.readString(this.folder.resolve("messages/en.yml")));
    }
}
