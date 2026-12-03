package com.github.groundbreakingmc.mylib.database.kv.encoders;

import com.github.groundbreakingmc.mylib.database.kv.KeyValueEncoder;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.github.groundbreakingmc.mylib.database.kv.encoders.utils.ByteUtils.bytesToLong;
import static com.github.groundbreakingmc.mylib.database.kv.encoders.utils.ByteUtils.putLong;

/**
 * Encodes UUIDs as 16 bytes.
 */
public final class UUIDEncoder implements KeyValueEncoder<UUID> {

    @Override
    public byte @NotNull [] encode(@NotNull UUID value) {
        final byte[] result = new byte[16];
        putLong(result, 0, value.getMostSignificantBits());
        putLong(result, 8, value.getLeastSignificantBits());
        return result;
    }

    @Override
    public @NotNull UUID decode(byte @NotNull [] data) {
        return new UUID(
                bytesToLong(data, 0),
                bytesToLong(data, 8)
        );
    }
}
