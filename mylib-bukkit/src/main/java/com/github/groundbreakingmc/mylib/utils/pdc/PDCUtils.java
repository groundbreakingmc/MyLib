package com.github.groundbreakingmc.mylib.utils.pdc;

import lombok.experimental.UtilityClass;
import org.bukkit.Chunk;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.BlockVector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Stores data of single blocks in the persistent data container of their chunk. Each block gets
 * its own container under a key made of the namespace and the position of the block in the chunk.
 */
@SuppressWarnings("unused")
@UtilityClass
public class PDCUtils {

    private final int X_PRIME = 40;
    private final int Y_PRIME = 20;

    /**
     * Reads a value stored for a block.
     *
     * @param block     the block
     * @param namespace the namespace of the container key, usually the plugin name
     * @param dataKey   the key of the value
     * @param dataType  the type of the value
     * @param <T>       the primitive type it is stored as
     * @param <Z>       the type of the value
     * @return the value, or {@code null} if there is none
     */
    public <T, Z> @Nullable Z getBlockData(@NotNull Block block,
                                           @NotNull String namespace,
                                           @NotNull NamespacedKey dataKey,
                                           @NotNull PersistentDataType<T, Z> dataType) {
        return getBlockData(block.getChunk(), getBlockKey(namespace, block), dataKey, dataType);
    }

    /**
     * Reads a value stored in a block container of the chunk.
     *
     * @param chunk        the chunk
     * @param containerKey the key of the block container, see {@link #getBlockKey}
     * @param dataKey      the key of the value
     * @param dataType     the type of the value
     * @param <T>          the primitive type it is stored as
     * @param <Z>          the type of the value
     * @return the value, or {@code null} if there is none
     */
    public <T, Z> @Nullable Z getBlockData(@NotNull Chunk chunk,
                                           @NotNull NamespacedKey containerKey,
                                           @NotNull NamespacedKey dataKey,
                                           @NotNull PersistentDataType<T, Z> dataType) {
        final PersistentDataContainer blockContainer = getContainerForRead(chunk, containerKey);
        return blockContainer != null ? blockContainer.get(dataKey, dataType) : null;
    }

    /**
     * Stores a value for a block.
     *
     * @param block     the block
     * @param namespace the namespace of the container key, usually the plugin name
     * @param dataKey   the key of the value
     * @param dataType  the type of the value
     * @param value     the value
     * @param <T>       the primitive type it is stored as
     * @param <Z>       the type of the value
     */
    public <T, Z> void setBlockData(@NotNull Block block,
                                    @NotNull String namespace,
                                    @NotNull NamespacedKey dataKey,
                                    @NotNull PersistentDataType<T, Z> dataType,
                                    @NotNull Z value) {
        setBlockData(block.getChunk(), getBlockKey(namespace, block), dataKey, dataType, value);
    }

    /**
     * Stores a value in a block container of the chunk.
     *
     * @param chunk        the chunk
     * @param containerKey the key of the block container, see {@link #getBlockKey}
     * @param dataKey      the key of the value
     * @param dataType     the type of the value
     * @param value        the value
     * @param <T>          the primitive type it is stored as
     * @param <Z>          the type of the value
     */
    public <T, Z> void setBlockData(@NotNull Chunk chunk,
                                    @NotNull NamespacedKey containerKey,
                                    @NotNull NamespacedKey dataKey,
                                    @NotNull PersistentDataType<T, Z> dataType,
                                    @NotNull Z value) {
        final PersistentDataContainer chunkContainer = chunk.getPersistentDataContainer();
        final PersistentDataContainer blockContainer = getContainerForWrite(chunk, containerKey);

        blockContainer.set(dataKey, dataType, value);

        if (!blockContainer.isEmpty()) {
            chunkContainer.set(containerKey, PersistentDataType.TAG_CONTAINER, blockContainer);
        } else {
            chunkContainer.remove(containerKey);
        }
    }

    /**
     * Removes a value stored for a block. The block container is removed when it becomes empty.
     *
     * @param block     the block
     * @param namespace the namespace of the container key, usually the plugin name
     * @param dataKey   the key of the value
     */
    public void removeBlockData(@NotNull Block block,
                                @NotNull String namespace,
                                @NotNull NamespacedKey dataKey) {
        removeBlockData(block.getChunk(), getBlockKey(namespace, block), dataKey);
    }

    /**
     * Removes a value from a block container of the chunk. The block container is removed when it
     * becomes empty.
     *
     * @param chunk        the chunk
     * @param containerKey the key of the block container, see {@link #getBlockKey}
     * @param dataKey      the key of the value
     */
    public void removeBlockData(@NotNull Chunk chunk,
                                @NotNull NamespacedKey containerKey,
                                @NotNull NamespacedKey dataKey) {
        final PersistentDataContainer blockContainer = getContainerForRead(chunk, containerKey);
        if (blockContainer != null) {
            blockContainer.remove(dataKey);

            final PersistentDataContainer chunkContainer = chunk.getPersistentDataContainer();
            if (!blockContainer.isEmpty()) {
                chunkContainer.set(containerKey, PersistentDataType.TAG_CONTAINER, blockContainer);
            } else {
                chunkContainer.remove(containerKey);
            }
        }
    }

    /**
     * Returns the key of the container of a block.
     *
     * @param namespace the namespace of the key, usually the plugin name
     * @param block     the block
     * @return the key
     */
    public @NotNull NamespacedKey getBlockKey(@NotNull String namespace, @NotNull Block block) {
        return new NamespacedKey(namespace, Integer.toString(generateBlockHash(block)));
    }

    /**
     * Returns the container of a block to read from.
     *
     * @param block     the block
     * @param namespace the namespace of the container key, usually the plugin name
     * @return the container, or {@code null} if the block has no data
     */
    public @Nullable PersistentDataContainer getContainerForRead(@NotNull Block block, @NotNull String namespace) {
        return getContainerForRead(block.getChunk(), getBlockKey(namespace, block));
    }

    /**
     * Returns a block container of the chunk to read from.
     *
     * @param chunk        the chunk
     * @param containerKey the key of the block container
     * @return the container, or {@code null} if the block has no data
     */
    public @Nullable PersistentDataContainer getContainerForRead(@NotNull Chunk chunk,
                                                                 @NotNull NamespacedKey containerKey) {
        return chunk.getPersistentDataContainer()
                .get(containerKey, PersistentDataType.TAG_CONTAINER);
    }

    /**
     * Returns the container of a block to write to. Changes are saved only after the container is
     * set back into the chunk, as {@link #setBlockData} does.
     *
     * @param block     the block
     * @param namespace the namespace of the container key, usually the plugin name
     * @return the container of the block, or a new empty one
     */
    public @NotNull PersistentDataContainer getContainerForWrite(@NotNull Block block, @NotNull String namespace) {
        return getContainerForWrite(block.getChunk(), getBlockKey(namespace, block));
    }

    /**
     * Returns a block container of the chunk to write to. Changes are saved only after the container
     * is set back into the chunk, as {@link #setBlockData} does.
     *
     * @param chunk        the chunk
     * @param containerKey the key of the block container
     * @return the container of the block, or a new empty one
     */
    public @NotNull PersistentDataContainer getContainerForWrite(@NotNull Chunk chunk,
                                                                 @NotNull NamespacedKey containerKey) {
        final PersistentDataContainer chunkContainer = chunk.getPersistentDataContainer();
        final PersistentDataContainer blockContainer = chunkContainer.get(containerKey, PersistentDataType.TAG_CONTAINER);
        return blockContainer != null ? blockContainer : chunkContainer.getAdapterContext().newPersistentDataContainer();
    }

    /**
     * Encodes the position of a block inside its chunk into one number.
     *
     * @param block the block
     * @return the height in the high bits, then z and x inside the chunk, 4 bits each
     */
    public int generateBlockHash(@NotNull Block block) {
        final int x = block.getX() & 0xF;
        final int y = block.getY();
        final int z = block.getZ() & 0xF;
        return (y << 8) | (z << 4) | x;
    }

    /**
     * Decodes a number from {@link #generateBlockHash} back into the position of a block.
     *
     * @param chunk   the chunk of the block
     * @param encoded the encoded position
     * @return the position in the world
     */
    public @NotNull BlockVector tryRecover(@NotNull Chunk chunk, int encoded) {
        final int x = encoded & 0xF;
        final int z = (encoded >> 4) & 0xF;
        final int y = encoded >> 8;
        return new BlockVector((chunk.getX() << 4) + x, y, (chunk.getZ() << 4) + z);
    }
}
