package com.github.groundbreakingmc.mylib.config;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

final class DurationsTest {

    @Test
    void readsEveryUnit() {
        assertEquals(Duration.ofMillis(500), Durations.parse("500ms"));
        assertEquals(Duration.ofMillis(1_500), Durations.parse("1.5s"));
        assertEquals(Duration.ofMinutes(2), Durations.parse("2m"));
        assertEquals(Duration.ofHours(3), Durations.parse("3h"));
        assertEquals(Duration.ofDays(8), Durations.parse("1w1d"));
        assertEquals(Duration.ofMinutes(90), Durations.parse(" 1H30M "));
        assertEquals(Duration.ofMillis(60_500), Durations.parse("1m500ms"));
        assertEquals(Duration.ZERO, Durations.parse("0"));
    }

    @Test
    void readsRussianUnits() {
        assertEquals(Duration.ofMillis(500), Durations.parse("500мс"));
        assertEquals(Duration.ofMinutes(90), Durations.parse("1ч30м"));
        assertEquals(Duration.ofDays(8).plusSeconds(5), Durations.parse("1н1д5с"));
    }

    @Test
    void refusesEverythingElse() {
        for (final String text : new String[]{"", "5", "s", "5 sec", "5x", "-5s", "1h 30m", "5s!", "99999999999999999999w"}) {
            assertNull(Durations.parse(text), text);
        }
    }
}
