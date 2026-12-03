package com.github.groundbreakingmc.mylib.database.kv.encoders.bukkit;

import com.github.groundbreakingmc.mylib.database.kv.KeyValueEncoder;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static com.github.groundbreakingmc.mylib.database.kv.encoders.utils.ByteUtils.*;

/**
 * Stores a block as its world UUID and block coordinates.
 *
 * <p>Decoding returns {@code null} if the world is not loaded.
 */
public final class BlockEncoder implements KeyValueEncoder<Block> {

    @Override
    public byte @NotNull [] encode(@NotNull Block block) {
        final byte[] result = new byte[8 + 4 + 4 + 4];

        int offset = 0;

        // world UUID (2 long)
        final UUID worldId = block.getWorld().getUID();
        putLong(result, offset, worldId.getMostSignificantBits());
        offset += 8;
        putLong(result, offset, worldId.getLeastSignificantBits());
        offset += 8;

        // coords
        putInt(result, offset, block.getX());
        offset += 4;
        putInt(result, offset, block.getY());
        offset += 4;
        putInt(result, offset, block.getZ());

        return result;
    }

    @Override
    public @Nullable Block decode(byte @NotNull [] data) {

        int offset = 0;

        final long msb = bytesToLong(data, offset);
        offset += 8;

        final long lsb = bytesToLong(data, offset);
        offset += 8;

        final World world = Bukkit.getWorld(new UUID(msb, lsb));

        final int x = bytesToInt(data, offset);
        offset += 4;

        final int y = bytesToInt(data, offset);
        offset += 4;

        final int z = bytesToInt(data, offset);

        return world != null ? world.getBlockAt(x, y, z) : null;
    }
}
