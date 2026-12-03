package com.github.groundbreakingmc.mylib.utils.pdc;

import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The data of one block, stored in the persistent data container of its chunk through
 * {@link PDCUtils}.
 */
@SuppressWarnings("unused")
public final class CustomBlockData {

    private final Block block;
    private final NamespacedKey containerKey;

    /**
     * Creates access to the data of a block.
     *
     * @param namespace the namespace of the container key, usually the plugin name
     * @param block     the block
     */
    public CustomBlockData(@NotNull String namespace, @NotNull Block block) {
        this.block = block;
        this.containerKey = PDCUtils.getBlockKey(namespace, block);
    }

    /**
     * Reads a value.
     *
     * @param dataKey  the key of the value
     * @param dataType the type of the value
     * @param <T>      the primitive type it is stored as
     * @param <Z>      the type of the value
     * @return the value, or {@code null} if there is none
     */
    public <T, Z> @Nullable Z get(@NotNull NamespacedKey dataKey, @NotNull PersistentDataType<T, Z> dataType) {
        return PDCUtils.getBlockData(this.block.getChunk(), this.containerKey, dataKey, dataType);
    }

    /**
     * Stores a value.
     *
     * @param dataKey  the key of the value
     * @param dataType the type of the value
     * @param value    the value
     * @param <T>      the primitive type it is stored as
     * @param <Z>      the type of the value
     */
    public <T, Z> void set(@NotNull NamespacedKey dataKey,
                           @NotNull PersistentDataType<T, Z> dataType,
                           @NotNull Z value) {
        PDCUtils.setBlockData(this.block.getChunk(), this.containerKey, dataKey, dataType, value);
    }

    /**
     * Removes a value.
     *
     * @param dataKey the key of the value
     */
    public void remove(@NotNull NamespacedKey dataKey) {
        PDCUtils.removeBlockData(this.block.getChunk(), this.containerKey, dataKey);
    }
}
