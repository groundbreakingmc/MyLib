package com.github.groundbreakingmc.mylib.database.kv.encoders;

import com.github.groundbreakingmc.mylib.database.kv.KeyValueEncoder;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;

/**
 * Encodes strings as UTF-8.
 */
public final class StringEncoder implements KeyValueEncoder<String> {

    @Override
    public byte @NotNull [] encode(@NotNull String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public @NotNull String decode(byte @NotNull [] data) {
        return new String(data, StandardCharsets.UTF_8);
    }
}
