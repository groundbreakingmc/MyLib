package com.github.groundbreakingmc.mylib.database.kv.encoders.bukkit;

import com.github.groundbreakingmc.mylib.database.kv.KeyValueEncoder;
import com.github.groundbreakingmc.mylib.database.kv.encoders.UUIDEncoder;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

/**
 * Stores a player as their UUID and decodes it with {@link Bukkit#getOfflinePlayer(java.util.UUID)}.
 */
public final class PlayerEncoder implements KeyValueEncoder<OfflinePlayer> {

    private final UUIDEncoder uuidEncoder = new UUIDEncoder();

    @Override
    public byte @NotNull [] encode(@NotNull OfflinePlayer value) {
        return this.uuidEncoder.encode(value.getUniqueId());
    }

    @Override
    public @NotNull OfflinePlayer decode(byte @NotNull [] data) {
        return Bukkit.getOfflinePlayer(
                this.uuidEncoder.decode(data)
        );
    }
}
