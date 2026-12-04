package com.github.groundbreakingmc.mylib.database.kv.encoders;

import com.github.groundbreakingmc.mylib.database.kv.KeyValueEncoder;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;

import static com.github.groundbreakingmc.mylib.database.kv.encoders.utils.ByteUtils.bytesToLong;
import static com.github.groundbreakingmc.mylib.database.kv.encoders.utils.ByteUtils.putLong;

/**
 * Stores an instant as its epoch milliseconds, so anything finer is lost.
 */
public final class InstantEncoder implements KeyValueEncoder<Instant> {

    @Override
    public byte @NotNull [] encode(@NotNull Instant value) {
        final byte[] result = new byte[Long.BYTES];
        putLong(result, 0, value.toEpochMilli());
        return result;
    }

    @Override
    public @NotNull Instant decode(byte @NotNull [] data) {
        return Instant.ofEpochMilli(bytesToLong(data, 0));
    }
}
