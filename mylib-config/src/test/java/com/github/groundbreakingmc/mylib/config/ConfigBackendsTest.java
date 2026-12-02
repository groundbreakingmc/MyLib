package com.github.groundbreakingmc.mylib.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class ConfigBackendsTest {

    // The tests run without Configurate and Lightbend Config.
    @Test
    void loadsWithoutTheLibraries() {
        assertThrows(ClassNotFoundException.class, () -> Class.forName("org.spongepowered.configurate.ConfigurateException"));
        assertNotNull(ConfigBackends.CONFIGURATE_YAML);
        assertNotNull(ConfigBackends.CONFIGURATE_HOCON);
        assertNotNull(ConfigBackends.LIGHTBEND_HOCON);
    }
}
