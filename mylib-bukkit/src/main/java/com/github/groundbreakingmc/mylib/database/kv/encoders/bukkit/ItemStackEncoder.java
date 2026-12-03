package com.github.groundbreakingmc.mylib.database.kv.encoders.bukkit;

import com.github.groundbreakingmc.mylib.database.kv.KeyValueEncoder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Stores an item with Paper's {@link ItemStack#serializeAsBytes()}.
 */
public final class ItemStackEncoder implements KeyValueEncoder<ItemStack> {

    @Override
    public byte @NotNull [] encode(@NotNull ItemStack item) {
        return item.serializeAsBytes();
    }

    @Override
    public @NotNull ItemStack decode(byte @NotNull [] data) {
        return ItemStack.deserializeBytes(data);
    }
}
