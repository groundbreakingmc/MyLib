package com.github.groundbreakingmc.mylib.nms;

import com.github.groundbreakingmc.mylib.reflect.JavaInvoker;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

/**
 * Registry of commonly used NMS/OBC classes and pre-built frequent operations.
 */
public final class NmsClasses {

    // ─── World ────────────────────────────────────────────────────────────────
    private static volatile Class<?> entity;
    private static volatile Class<?> entityPlayer;
    private static volatile Class<?> serverLevel;

    // ─── Server ───────────────────────────────────────────────────────────────
    private static volatile Class<?> minecraftServer;

    // ─── CraftBukkit ──────────────────────────────────────────────────────────
    private static volatile Class<?> craftEntity;
    private static volatile Class<?> craftPlayer;
    private static volatile Class<?> craftWorld;

    // ─── Pre-built operations ─────────────────────────────────────────────────
    private static volatile Function<Object, Object> getEntityHandle;

    private NmsClasses() {
    }

    /**
     * Returns the NMS entity class, {@code Entity}. Found on the first call.
     *
     * @return the class
     * @throws IllegalStateException if the class is not found
     */
    public static @NotNull Class<?> entity() {
        if (entity == null) entity = requireNms("world.entity.Entity", "Entity");
        return entity;
    }

    /**
     * Returns the NMS server player class, {@code ServerPlayer}, {@code EntityPlayer} before Mojang mappings. Found on the first call.
     *
     * @return the class
     * @throws IllegalStateException if the class is not found
     */
    public static @NotNull Class<?> entityPlayer() {
        if (entityPlayer == null) entityPlayer = requireNms("server.level.ServerPlayer", "EntityPlayer");
        return entityPlayer;
    }

    /**
     * Returns the NMS server world class, {@code ServerLevel}, {@code WorldServer} before Mojang mappings. Found on the first call.
     *
     * @return the class
     * @throws IllegalStateException if the class is not found
     */
    public static @NotNull Class<?> serverLevel() {
        if (serverLevel == null) serverLevel = requireNms("server.level.ServerLevel", "WorldServer");
        return serverLevel;
    }

    /**
     * Returns the NMS server class, {@code MinecraftServer}. Found on the first call.
     *
     * @return the class
     * @throws IllegalStateException if the class is not found
     */
    public static @NotNull Class<?> minecraftServer() {
        if (minecraftServer == null) minecraftServer = requireNms("server.MinecraftServer", "MinecraftServer");
        return minecraftServer;
    }

    /**
     * Returns the CraftBukkit class {@code CraftEntity}. Found on the first call.
     *
     * @return the class
     * @throws IllegalStateException if the class is not found
     */
    public static @NotNull Class<?> craftEntity() {
        if (craftEntity == null) craftEntity = requireObc("entity.CraftEntity");
        return craftEntity;
    }

    /**
     * Returns the CraftBukkit class {@code CraftPlayer}. Found on the first call.
     *
     * @return the class
     * @throws IllegalStateException if the class is not found
     */
    public static @NotNull Class<?> craftPlayer() {
        if (craftPlayer == null) craftPlayer = requireObc("entity.CraftPlayer");
        return craftPlayer;
    }

    /**
     * Returns the CraftBukkit class {@code CraftWorld}. Found on the first call.
     *
     * @return the class
     * @throws IllegalStateException if the class is not found
     */
    public static @NotNull Class<?> craftWorld() {
        if (craftWorld == null) craftWorld = requireObc("CraftWorld");
        return craftWorld;
    }

    // ─── Common operations ────────────────────────────────────────────────────

    /**
     * Returns the NMS entity behind a CraftBukkit entity.
     *
     * @param craftEntity the CraftBukkit entity, such as a {@code CraftPlayer}
     * @return the NMS entity
     */
    public static @NotNull Object getHandle(@NotNull Object craftEntity) {
        if (getEntityHandle == null) {
            getEntityHandle = JavaInvoker
                    .virtual(craftEntity(), "getHandle", entity())
                    .asFunction();
        }
        return getEntityHandle.apply(craftEntity);
    }

    /**
     * Returns the NMS entity behind a Bukkit entity.
     *
     * @param entity the Bukkit entity
     * @return the NMS entity
     */
    public static @NotNull Object getHandle(@NotNull org.bukkit.entity.Entity entity) {
        return getHandle((Object) entity);
    }

    // ─── Internal ─────────────────────────────────────────────────────────────

    private static Class<?> requireNms(String modern, String legacy) {
        final Class<?> c = NmsUtils.nmsClass(modern, legacy);
        if (c == null) throw new IllegalStateException("NMS class not found: " + modern + " / " + legacy);
        return c;
    }

    private static Class<?> requireObc(String name) {
        final Class<?> c = NmsUtils.obcClass(name);
        if (c == null) throw new IllegalStateException("OBC class not found: " + name);
        return c;
    }
}
