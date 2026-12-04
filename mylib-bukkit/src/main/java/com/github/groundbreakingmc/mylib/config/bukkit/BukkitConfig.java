package com.github.groundbreakingmc.mylib.config.bukkit;

import com.github.groundbreakingmc.mylib.config.Config;
import com.github.groundbreakingmc.mylib.config.ConfigLocation;
import com.github.groundbreakingmc.mylib.config.ConfigSerializer;
import com.github.groundbreakingmc.mylib.config.SerializerRegistry;
import com.github.groundbreakingmc.mylib.config.exception.ConfigException;
import com.github.groundbreakingmc.mylib.config.exception.ConfigMissingPathException;
import com.github.groundbreakingmc.mylib.config.exception.SerializerNotFoundException;
import com.github.groundbreakingmc.mylib.config.serializer.bukkit.*;
import com.github.groundbreakingmc.mylib.config.source.ConfigSource;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * {@link Config} subclass for Bukkit platforms.
 *
 * <p>Automatically registers serializers for:
 * {@link Location}, {@link Material}, {@link Sound}, {@link World}, {@link PotionEffectType}.
 * User-supplied serializers (registered via {@link SerializerRegistry#register} before construction)
 * are never overwritten.
 *
 * <p>Sub-sections returned by {@link #findSection} / {@link #sectionOr} are also
 * {@code BukkitConfig} instances — the {@link #wrap} override ensures that.
 *
 * <p>Loaded with any backend, for example
 * {@code ConfigFactory.of(file).backend(BukkitYamlSource::load).load(BukkitConfig::new)}.
 */
public final class BukkitConfig extends Config {

    /**
     * Creates a config.
     *
     * @param source   where the values are read from
     * @param registry the serializers of custom types
     * @param location the file and the section the values are in, for errors
     */
    public BukkitConfig(@NotNull ConfigSource source, @NotNull SerializerRegistry registry, @NotNull ConfigLocation location) {
        super(source, registry, location);
        this.registerBuiltins();
    }

    // ── Auto-registration ─────────────────────────────────────────────────────

    private void registerBuiltins() {
        this.registry.registerIfAbsent(Location.class, LocationSerializer.INSTANCE);
        this.registry.registerIfAbsent(Material.class, MaterialSerializer.INSTANCE);
        this.registry.registerIfAbsent(Sound.class, SoundSerializer.INSTANCE);
        this.registry.registerIfAbsent(World.class, WorldSerializer.INSTANCE);
        this.registry.registerIfAbsent(PotionEffectType.class, PotionEffectTypeSerializer.INSTANCE);
    }

    // ── Sub-sections stay BukkitConfig ────────────────────────────────────────

    @Override
    protected @NotNull Config wrap(@NotNull ConfigSource source, @NotNull ConfigLocation location) {
        return new BukkitConfig(source, this.registry, location);
    }

    // ── Location ──────────────────────────────────────────────────────────────

    /**
     * Reads a location: a section with {@code world}, {@code x}, {@code y}, {@code z}, {@code yaw} and
     * {@code pitch}. Missing numbers are 0.
     *
     * @param path where the location is
     * @return the location
     * @throws ConfigMissingPathException if the path is missing or the world is not loaded
     */
    public @NotNull Location findLocation(@NotNull String path) {
        return this.find(Location.class, path);
    }

    /**
     * Reads a location: a section with {@code world}, {@code x}, {@code y}, {@code z}, {@code yaw} and
     * {@code pitch}. Missing numbers are 0.
     *
     * @param path where the location is
     * @param def  the location if the path is missing or the world is not loaded
     * @return the location, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable Location locationOr(@NotNull String path, @Nullable Location def) {
        return this.getOr(Location.class, path, def);
    }

    // ── Material ──────────────────────────────────────────────────────────────

    /**
     * Reads a material by its name, such as {@code DIAMOND}.
     *
     * @param path where the material is
     * @return the material
     * @throws ConfigMissingPathException if the path is missing or names no material
     */
    public @NotNull Material findMaterial(@NotNull String path) {
        return this.find(Material.class, path);
    }

    /**
     * Reads a material by its name, such as {@code DIAMOND}.
     *
     * @param path where the material is
     * @param def  the material if the path is missing or names no material
     * @return the material, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable Material materialOr(@NotNull String path, @Nullable Material def) {
        return this.getOr(Material.class, path, def);
    }

    /**
     * Reads a list of materials by their names. Names of no material are skipped.
     *
     * @param path where the list is
     * @return a new list, or {@code null} if the path is missing
     */
    public @Nullable List<Material> materialList(@NotNull String path) {
        return this.deserializeList(Material.class, path);
    }

    /**
     * Reads a list of materials by their names. Names of no material are skipped.
     *
     * @param path where the list is
     * @param def  the list if the path is missing
     * @return a new list, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable List<Material> materialListOr(@NotNull String path, @Nullable List<Material> def) {
        final List<Material> value = this.materialList(path);
        return value != null ? value : def;
    }

    /**
     * Reads the name of a material that can be an item, such as {@code diamond}.
     *
     * @param path where the name is
     * @param def  the item if the path is missing
     * @return the item, or {@code def}
     * @throws ConfigException if the value is not an item
     */
    @Contract("_, !null -> !null")
    public @Nullable Material itemOr(@NotNull String path, @Nullable Material def) {
        final Object raw = this.source.raw(path);
        if (raw == null) return def;
        final Material material = Material.matchMaterial(raw.toString().strip());
        if (material == null || !material.isItem()) throw this.error(path, "must be an item, got '" + raw + "'");
        return material;
    }

    // ── Color ─────────────────────────────────────────────────────────────────

    /**
     * Reads a color written as {@code #rrggbb} or {@code r, g, b}.
     *
     * @param path where the color is
     * @param def  the color if the path is missing
     * @return the color, or {@code def}
     * @throws ConfigException if the value is not a color
     */
    @Contract("_, !null -> !null")
    public @Nullable Color colorOr(@NotNull String path, @Nullable Color def) {
        final Object raw = this.source.raw(path);
        if (raw == null) return def;
        final String text = raw.toString().strip();
        try {
            if (text.startsWith("#") && text.length() == 7) return Color.fromRGB(Integer.parseInt(text.substring(1), 16));
            final String[] parts = text.split(",");
            if (parts.length == 3) {
                return Color.fromRGB(Integer.parseInt(parts[0].strip()), Integer.parseInt(parts[1].strip()),
                        Integer.parseInt(parts[2].strip()));
            }
        } catch (final IllegalArgumentException notAColor) {
            // Not a number, or a part outside 0-255: reported below.
        }
        throw this.error(path, "must be a color as 'r, g, b' or '#rrggbb', got '" + text + "'");
    }

    // ── Sound ─────────────────────────────────────────────────────────────────

    /**
     * Reads a sound by its name, such as {@code ENTITY_PLAYER_LEVELUP}.
     *
     * @param path where the sound is
     * @return the sound
     * @throws ConfigMissingPathException if the path is missing or names no sound
     */
    public @NotNull Sound findSound(@NotNull String path) {
        return this.find(Sound.class, path);
    }

    /**
     * Reads a sound by its name, such as {@code ENTITY_PLAYER_LEVELUP}.
     *
     * @param path where the sound is
     * @param def  the sound if the path is missing or names no sound
     * @return the sound, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable Sound soundOr(@NotNull String path, @Nullable Sound def) {
        return this.getOr(Sound.class, path, def);
    }

    /**
     * Reads a list of sounds by their names. Names of no sound are skipped.
     *
     * @param path where the list is
     * @return a new list, or {@code null} if the path is missing
     */
    public @Nullable List<Sound> soundList(@NotNull String path) {
        return this.deserializeList(Sound.class, path);
    }

    /**
     * Reads a list of sounds by their names. Names of no sound are skipped.
     *
     * @param path where the list is
     * @param def  the list if the path is missing
     * @return a new list, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable List<Sound> soundListOr(@NotNull String path, @Nullable List<Sound> def) {
        final List<Sound> value = this.soundList(path);
        return value != null ? value : def;
    }

    // ── World ─────────────────────────────────────────────────────────────────

    /**
     * Reads a loaded world by its name.
     *
     * @param path where the world is
     * @return the world
     * @throws ConfigMissingPathException if the path is missing or names no world
     */
    public @NotNull World findWorld(@NotNull String path) {
        return this.find(World.class, path);
    }

    /**
     * Reads a loaded world by its name.
     *
     * @param path where the world is
     * @param def  the world if the path is missing or names no world
     * @return the world, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable World worldOr(@NotNull String path, @Nullable World def) {
        return this.getOr(World.class, path, def);
    }

    /**
     * Reads a list of worlds by their names. Names of no world are skipped.
     *
     * @param path where the list is
     * @return a new list, or {@code null} if the path is missing
     */
    public @Nullable List<World> worldList(@NotNull String path) {
        return this.deserializeList(World.class, path);
    }

    /**
     * Reads a list of worlds by their names. Names of no world are skipped.
     *
     * @param path where the list is
     * @param def  the list if the path is missing
     * @return a new list, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable List<World> worldListOr(@NotNull String path, @Nullable List<World> def) {
        final List<World> value = this.worldList(path);
        return value != null ? value : def;
    }

    // ── PotionEffectType ──────────────────────────────────────────────────────

    /**
     * Reads a potion effect type by its name, such as {@code SPEED}.
     *
     * @param path where the effect is
     * @return the effect
     * @throws ConfigMissingPathException if the path is missing or names no effect
     */
    public @NotNull PotionEffectType findEffect(@NotNull String path) {
        return this.find(PotionEffectType.class, path);
    }

    /**
     * Reads a potion effect type by its name, such as {@code SPEED}.
     *
     * @param path where the effect is
     * @param def  the effect if the path is missing or names no effect
     * @return the effect, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable PotionEffectType effectOr(@NotNull String path, @Nullable PotionEffectType def) {
        return this.getOr(PotionEffectType.class, path, def);
    }

    /**
     * Reads a list of effects by their names. Names of no effect are skipped.
     *
     * @param path where the list is
     * @return a new list, or {@code null} if the path is missing
     */
    public @Nullable List<PotionEffectType> effectList(@NotNull String path) {
        return this.deserializeList(PotionEffectType.class, path);
    }

    /**
     * Reads a list of effects by their names. Names of no effect are skipped.
     *
     * @param path where the list is
     * @param def  the list if the path is missing
     * @return a new list, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable List<PotionEffectType> effectListOr(@NotNull String path, @Nullable List<PotionEffectType> def) {
        final List<PotionEffectType> value = this.effectList(path);
        return value != null ? value : def;
    }

    // ── Shared list helper ────────────────────────────────────────────────────

    private <T> @Nullable List<T> deserializeList(Class<T> type, String path) {
        final List<?> raw = this.source.list(path);
        if (raw == null) return null;

        final ConfigSerializer<T> serializer = this.registry.get(type);
        if (serializer == null) throw new SerializerNotFoundException(path, type);

        final List<T> result = new ArrayList<>(raw.size());
        for (final Object element : raw) {
            if (element == null) continue;
            final T value = serializer.deserialize(element, path);
            if (value != null) result.add(value);
        }
        return result;
    }
}
