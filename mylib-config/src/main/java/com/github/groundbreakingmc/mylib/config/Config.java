package com.github.groundbreakingmc.mylib.config;

import com.github.groundbreakingmc.mylib.config.annotation.ConfigField;
import com.github.groundbreakingmc.mylib.config.annotation.ConfigSection;
import com.github.groundbreakingmc.mylib.config.exception.ConfigException;
import com.github.groundbreakingmc.mylib.config.exception.ConfigMissingPathException;
import com.github.groundbreakingmc.mylib.config.exception.SerializerNotFoundException;
import com.github.groundbreakingmc.mylib.config.source.ConfigSource;
import com.github.groundbreakingmc.mylib.config.source.MapSource;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Platform-agnostic config wrapper.
 *
 * <p>Delegates raw reads to a {@link ConfigSource} (the backend layer),
 * and exposes two access patterns for every type:
 * <ul>
 *   <li>{@code findX(path)} — returns the value, throws {@link ConfigMissingPathException} if absent.</li>
 *   <li>{@code xOr(path, def)} — returns the value, or {@code def} if absent.</li>
 * </ul>
 *
 * <p>An {@code xOr} method takes a value of another type for a missing one. The checked reads, such
 * as {@link #intAtLeast} and {@link #durationOr}, throw a {@link ConfigException} for it.
 *
 * <p>Custom types are resolved through a {@link SerializerRegistry}.
 * Subclasses (e.g. {@code BukkitConfig} from mylib-bukkit) override {@link #wrap} to ensure sub-sections
 * are also returned as the right wrapper type, and may register platform-specific serializers.
 */
public class Config {

    protected final ConfigSource source;
    protected final SerializerRegistry registry;
    protected final ConfigLocation location;

    /**
     * Creates a config that is not from a file. Errors call it {@code config}.
     *
     * @param source   where the values are read from
     * @param registry the serializers of custom types
     */
    public Config(@NotNull ConfigSource source, @NotNull SerializerRegistry registry) {
        this(source, registry, new ConfigLocation("config", ""));
    }

    /**
     * Creates a config.
     *
     * @param source   where the values are read from
     * @param registry the serializers of custom types
     * @param location the file and the section the values are in, for errors
     */
    public Config(@NotNull ConfigSource source, @NotNull SerializerRegistry registry, @NotNull ConfigLocation location) {
        this.source = source;
        this.registry = registry;
        this.location = location;
    }

    // ── Errors ───────────────────────────────────────────────────────────────

    /**
     * Returns the file the values are in, for errors.
     *
     * @return the name, such as {@code messages/en.yml}
     */
    public @NotNull String fileName() {
        return this.location.fileName();
    }

    /**
     * Returns where a value is in the whole file, for messages about it.
     *
     * @param path the path inside this config, or an empty string for the config itself
     * @return the path from the top of the file, such as {@code questions[1].text}
     */
    public @NotNull String fullPath(@NotNull String path) {
        return this.location.at(path).path();
    }

    /**
     * Creates an error about a value. Its message has the file and the full path, which starts at
     * the top of the file even if this is a section.
     *
     * @param path    the path inside this config, or an empty string for the config itself
     * @param problem what is wrong with the value, such as {@code must be above 0}
     * @return the exception to throw
     */
    public @NotNull ConfigException error(@NotNull String path, @NotNull String problem) {
        final String fullPath = this.fullPath(path);
        return fullPath.isEmpty()
                ? new ConfigException(this.fileName(), problem)
                : new ConfigException(this.fileName(), fullPath, problem);
    }

    ConfigMissingPathException missing(String path) {
        return new ConfigMissingPathException(this.fileName(), this.fullPath(path));
    }

    // ── String ───────────────────────────────────────────────────────────────

    /**
     * Reads a string.
     *
     * @param path where the string is
     * @return the string
     * @throws ConfigMissingPathException if there is no string at the path
     */
    public @NotNull String findStr(@NotNull String path) {
        final String value = this.source.str(path);
        if (value == null) throw this.missing(path);
        return value;
    }

    /**
     * Reads a string.
     *
     * @param path where the string is
     * @param def  the string if there is none at the path
     * @return the string, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable String strOr(@NotNull String path, @Nullable String def) {
        final String value = this.source.str(path);
        return value != null ? value : def;
    }

    // ── Boolean ──────────────────────────────────────────────────────────────

    /**
     * Reads a boolean.
     *
     * @param path where the boolean is
     * @return the boolean
     * @throws ConfigMissingPathException if there is no boolean at the path
     */
    public boolean findBool(@NotNull String path) {
        final Boolean value = this.source.bool(path);
        if (value == null) throw this.missing(path);
        return value;
    }

    /**
     * Reads a boolean.
     *
     * @param path where the boolean is
     * @param def  the boolean if there is none at the path
     * @return the boolean, or {@code def}
     */
    public boolean boolOr(@NotNull String path, boolean def) {
        final Boolean value = this.source.bool(path);
        return value != null ? value : def;
    }

    // ── Integer ──────────────────────────────────────────────────────────────

    /**
     * Reads a whole number.
     *
     * @param path where the number is
     * @return the number
     * @throws ConfigMissingPathException if there is no whole number at the path
     */
    public int findInt(@NotNull String path) {
        final Integer value = this.source.integer(path);
        if (value == null) throw this.missing(path);
        return value;
    }

    /**
     * Reads a whole number.
     *
     * @param path where the number is
     * @param def  the number if there is none at the path
     * @return the number, or {@code def}
     */
    public int intOr(@NotNull String path, int def) {
        final Integer value = this.source.integer(path);
        return value != null ? value : def;
    }

    // ── Long ─────────────────────────────────────────────────────────────────

    /**
     * Reads a whole number of the {@code long} range.
     *
     * @param path where the number is
     * @return the number
     * @throws ConfigMissingPathException if there is no whole number at the path
     */
    public long findLong(@NotNull String path) {
        final Long value = this.source.lng(path);
        if (value == null) throw this.missing(path);
        return value;
    }

    /**
     * Reads a whole number of the {@code long} range.
     *
     * @param path where the number is
     * @param def  the number if there is none at the path
     * @return the number, or {@code def}
     */
    public long longOr(@NotNull String path, long def) {
        final Long value = this.source.lng(path);
        return value != null ? value : def;
    }

    // ── Double ───────────────────────────────────────────────────────────────

    /**
     * Reads a number.
     *
     * @param path where the number is
     * @return the number
     * @throws ConfigMissingPathException if there is no number at the path
     */
    public double findDouble(@NotNull String path) {
        final Double value = this.source.decimal(path);
        if (value == null) throw this.missing(path);
        return value;
    }

    /**
     * Reads a number.
     *
     * @param path where the number is
     * @param def  the number if there is none at the path
     * @return the number, or {@code def}
     */
    public double doubleOr(@NotNull String path, double def) {
        final Double value = this.source.decimal(path);
        return value != null ? value : def;
    }

    // ── Checked values ───────────────────────────────────────────────────────

    /**
     * Reads a whole number that must not be too small.
     *
     * @param path where the number is
     * @param def  the number if the path is missing
     * @param min  the smallest allowed number
     * @return the number
     * @throws ConfigException if the value is not a whole number or is below {@code min}
     */
    public int intAtLeast(@NotNull String path, int def, int min) {
        return (int) this.wholeNumber(path, def, min, Integer.MAX_VALUE, "must be a whole number, at least " + min);
    }

    /**
     * Reads a whole number that must be within bounds.
     *
     * @param path where the number is
     * @param def  the number if the path is missing
     * @param min  the smallest allowed number
     * @param max  the largest allowed number
     * @return the number
     * @throws ConfigException if the value is not a whole number or is out of the bounds
     */
    public int intBetween(@NotNull String path, int def, int min, int max) {
        return (int) this.wholeNumber(path, def, min, max, "must be a whole number from " + min + " to " + max);
    }

    private double wholeNumber(String path, int def, int min, int max, String problem) {
        if (this.source.raw(path) == null) return def;
        final Double value = this.source.decimal(path);
        if (value == null || value != Math.rint(value) || value < min || value > max) throw this.error(path, problem);
        return value;
    }

    /**
     * Reads a number that must not be too small.
     *
     * @param path where the number is
     * @param def  the number if the path is missing
     * @param min  the smallest allowed number
     * @return the number
     * @throws ConfigException if the value is not a finite number or is below {@code min}
     */
    public double doubleAtLeast(@NotNull String path, double def, double min) {
        if (this.source.raw(path) == null) return def;
        final Double value = this.source.decimal(path);
        if (value == null || !Double.isFinite(value) || value < min) {
            throw this.error(path, "must be a number, at least " + min);
        }
        return value;
    }

    /**
     * Reads a duration such as {@code 30s} or {@code 1h30m}, see {@link Durations#parse}.
     *
     * @param path where the duration is
     * @param def  the duration if the path is missing
     * @return the duration
     * @throws ConfigException if the value is not a duration with units
     */
    @Contract("_, !null -> !null")
    public @Nullable Duration durationOr(@NotNull String path, @Nullable Duration def) {
        final Object raw = this.source.raw(path);
        if (raw == null) return def;
        final Duration value = Durations.parse(raw.toString());
        if (value == null) {
            throw this.error(path, "must be a time with units, such as 500ms, 30s, 5m, 1h30m or 7d, got '" + raw + "'");
        }
        return value;
    }

    /**
     * Reads one of several words. Upper and lower case are the same.
     *
     * @param path    where the word is
     * @param def     the word if the path is missing
     * @param choices the allowed words in lower case
     * @return the word in lower case
     * @throws ConfigException if the value is not one of the words
     */
    @Contract("_, !null, _ -> !null")
    public @Nullable String choiceOr(@NotNull String path, @Nullable String def, @NotNull List<String> choices) {
        final Object raw = this.source.raw(path);
        if (raw == null) return def;
        final String value = raw.toString().strip().toLowerCase(Locale.ROOT);
        if (!choices.contains(value)) {
            throw this.error(path, "must be one of " + String.join(", ", choices) + ", got '" + raw + "'");
        }
        return value;
    }

    // ── List ─────────────────────────────────────────────────────────────────

    /**
     * Reads a list with elements of any type.
     *
     * @param path where the list is
     * @return the list
     * @throws ConfigMissingPathException if there is no list at the path
     */
    public @NotNull List<?> findList(@NotNull String path) {
        final List<?> value = this.source.list(path);
        if (value == null) throw this.missing(path);
        return value;
    }

    /**
     * Reads a list with elements of any type.
     *
     * @param path where the list is
     * @param def  the list if there is none at the path
     * @return the list, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable List<?> listOr(@NotNull String path, @Nullable List<?> def) {
        final List<?> value = this.source.list(path);
        return value != null ? value : def;
    }

    // ── String list ───────────────────────────────────────────────────────────

    /**
     * Reads a list of strings. Other elements become strings, and {@code null} elements are skipped.
     *
     * @param path where the list is
     * @return a new list
     * @throws ConfigMissingPathException if there is no list at the path
     */
    public @NotNull List<String> findStrList(@NotNull String path) {
        return toStrList(this.findList(path));
    }

    /**
     * Reads a list of strings. Other elements become strings, and {@code null} elements are skipped.
     *
     * @param path where the list is
     * @param def  the list if there is none at the path
     * @return a new list, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable List<String> strListOr(@NotNull String path, @Nullable List<String> def) {
        final List<?> raw = this.source.list(path);
        return raw != null ? toStrList(raw) : def;
    }

    private static List<String> toStrList(List<?> raw) {
        final List<String> result = new ArrayList<>(raw.size());
        for (final Object e : raw) {
            if (e != null) result.add(e.toString());
        }
        return result;
    }

    // ── Int list (fastutil) ───────────────────────────────────────────────────

    /**
     * Reads a list of whole numbers. Elements that are not numbers are skipped.
     *
     * @param path where the list is
     * @return a new list
     * @throws ConfigMissingPathException if there is no list at the path
     */
    public @NotNull IntList findIntList(@NotNull String path) {
        return toIntList(this.findList(path));
    }

    /**
     * Reads a list of whole numbers. Elements that are not numbers are skipped.
     *
     * @param path where the list is
     * @param def  the list if there is none at the path
     * @return a new list, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable IntList intListOr(@NotNull String path, @Nullable IntList def) {
        final List<?> raw = this.source.list(path);
        return raw != null ? toIntList(raw) : def;
    }

    private static IntList toIntList(List<?> raw) {
        final IntList result = new IntArrayList(raw.size());
        for (final Object e : raw) {
            if (e instanceof Number n) result.add(n.intValue());
        }
        return result;
    }

    // ── Long list (fastutil) ──────────────────────────────────────────────────

    /**
     * Reads a list of whole numbers of the {@code long} range. Elements that are not numbers are skipped.
     *
     * @param path where the list is
     * @return a new list
     * @throws ConfigMissingPathException if there is no list at the path
     */
    public @NotNull LongList findLongList(@NotNull String path) {
        return toLongList(this.findList(path));
    }

    /**
     * Reads a list of whole numbers of the {@code long} range. Elements that are not numbers are skipped.
     *
     * @param path where the list is
     * @param def  the list if there is none at the path
     * @return a new list, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable LongList longListOr(@NotNull String path, @Nullable LongList def) {
        final List<?> raw = this.source.list(path);
        return raw != null ? toLongList(raw) : def;
    }

    private static LongList toLongList(List<?> raw) {
        final LongList result = new LongArrayList(raw.size());
        for (final Object e : raw) {
            if (e instanceof Number n) result.add(n.longValue());
        }
        return result;
    }

    // ── Double list (fastutil) ────────────────────────────────────────────────

    /**
     * Reads a list of numbers. Elements that are not numbers are skipped.
     *
     * @param path where the list is
     * @return a new list
     * @throws ConfigMissingPathException if there is no list at the path
     */
    public @NotNull DoubleList findDoubleList(@NotNull String path) {
        return toDoubleList(this.findList(path));
    }

    /**
     * Reads a list of numbers. Elements that are not numbers are skipped.
     *
     * @param path where the list is
     * @param def  the list if there is none at the path
     * @return a new list, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable DoubleList doubleListOr(@NotNull String path, @Nullable DoubleList def) {
        final List<?> raw = this.source.list(path);
        return raw != null ? toDoubleList(raw) : def;
    }

    private static DoubleList toDoubleList(List<?> raw) {
        final DoubleList result = new DoubleArrayList(raw.size());
        for (final Object e : raw) {
            if (e instanceof Number n) result.add(n.doubleValue());
        }
        return result;
    }

    // ── Map ──────────────────────────────────────────────────────────────────

    /**
     * Reads a map with keys and values of any type.
     *
     * @param path where the map is
     * @return the map
     * @throws ConfigMissingPathException if there is no map at the path
     */
    public @NotNull Map<?, ?> findMap(@NotNull String path) {
        final Map<?, ?> value = this.source.map(path);
        if (value == null) throw this.missing(path);
        return value;
    }

    /**
     * Reads a map with keys and values of any type.
     *
     * @param path where the map is
     * @param def  the map if there is none at the path
     * @return the map, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable Map<?, ?> mapOr(@NotNull String path, @Nullable Map<String, ?> def) {
        final Map<?, ?> value = this.source.map(path);
        return value != null ? value : def;
    }

    // ── Section ──────────────────────────────────────────────────────────────

    /**
     * Returns a section as a config of the same type as this one.
     *
     * @param path where the section is
     * @return the section
     * @throws ConfigMissingPathException if there is no section at the path
     */
    public @NotNull Config findSection(@NotNull String path) {
        final ConfigSource section = this.source.section(path);
        if (section == null) throw this.missing(path);
        return this.wrap(section, this.location.at(path));
    }

    /**
     * Returns a section as a config of the same type as this one.
     *
     * @param path where the section is
     * @param def  the config if there is no section at the path
     * @return the section, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable Config sectionOr(@NotNull String path, @Nullable Config def) {
        final ConfigSource section = this.source.section(path);
        return section != null ? this.wrap(section, this.location.at(path)) : def;
    }

    // ── Section list ──────────────────────────────────────────────────────────

    /**
     * Returns the sections in a list as configs of the same type as this one. Elements that are not
     * sections are skipped.
     *
     * @param path where the list is
     * @return a new list
     * @throws ConfigMissingPathException if there is no list at the path
     */
    public @NotNull List<Config> findSectionList(@NotNull String path) {
        return this.toSectionList(path, this.findList(path));
    }

    /**
     * Returns the sections in a list as configs of the same type as this one. Elements that are not
     * sections are skipped.
     *
     * @param path where the list is
     * @param def  the list if there is none at the path
     * @return a new list, or {@code def}
     */
    @Contract("_, !null -> !null")
    public @Nullable List<Config> sectionListOr(@NotNull String path, @Nullable List<Config> def) {
        final List<?> raw = this.source.list(path);
        return raw != null ? this.toSectionList(path, raw) : def;
    }

    private List<Config> toSectionList(String path, List<?> raw) {
        final List<Config> result = new ArrayList<>(raw.size());
        for (int i = 0; i < raw.size(); i++) {
            if (raw.get(i) instanceof Map<?, ?> map) {
                @SuppressWarnings("unchecked") final ConfigSource section = new MapSource((Map<String, ?>) map);
                result.add(this.wrap(section, this.location.at(path + '[' + i + ']')));
            }
        }
        return result;
    }

    /**
     * Creates a child wrapper of the same type over the given source.
     * Override in subclasses to preserve the subtype across section traversal.
     *
     * @param source   the section's values
     * @param location where the section is
     * @return the wrapper
     */
    protected @NotNull Config wrap(@NotNull ConfigSource source, @NotNull ConfigLocation location) {
        return new Config(source, this.registry, location);
    }

    // ── Keys ─────────────────────────────────────────────────────────────────

    /**
     * Returns the keys of this config.
     *
     * @param deep {@code true} to also list the keys inside sections, as dotted paths such as {@code a.b}
     * @return a new set of the keys, in the order of the file
     */
    public @NotNull Set<String> keys(boolean deep) {
        return this.source.keys(deep);
    }

    // ── Custom typed (via SerializerRegistry) ─────────────────────────────────

    /**
     * Reads the raw value at {@code path} from the source and passes it to the registered
     * serializer. Returns {@code null} if the path is absent or the serializer returns {@code null}.
     *
     * @param type the type to read
     * @param path where the value is
     * @return the value, or {@code null}
     * @throws SerializerNotFoundException                                                        if no serializer is registered for {@code type}
     * @throws com.github.groundbreakingmc.mylib.config.exception.SerializerTypeMismatchException if the raw value's type is incompatible
     */
    public <T> @Nullable T get(@NotNull Class<T> type, @NotNull String path) {
        final ConfigSerializer<T> serializer = this.registry.get(type);
        if (serializer == null) throw new SerializerNotFoundException(path, type);
        final Object raw = this.source.raw(path);
        if (raw == null) return null;
        return serializer.deserialize(raw, path);
    }

    /**
     * Like {@link #get} but throws {@link ConfigMissingPathException} if the result is {@code null}.
     *
     * @param type the type to read
     * @param path where the value is
     * @return the value
     */
    public <T> @NotNull T find(@NotNull Class<T> type, @NotNull String path) {
        final T value = this.get(type, path);
        if (value == null) throw this.missing(path);
        return value;
    }

    /**
     * Like {@link #get} but returns {@code def} instead of {@code null}.
     *
     * @param type the type to read
     * @param path where the value is
     * @param def  the value if there is none at the path
     * @return the value, or {@code def}
     */
    @Contract("_, _, !null -> !null")
    public <T> @Nullable T getOr(@NotNull Class<T> type, @NotNull String path, @Nullable T def) {
        final T value = this.get(type, path);
        return value != null ? value : def;
    }

    // ── List of custom typed ─────────────────────────────────────────────────

    /**
     * Deserializes each element of the list at {@code path} via the registered serializer,
     * skipping elements that serialize to {@code null}.
     *
     * @param type the type of the elements
     * @param path where the list is
     * @return a new list
     * @throws ConfigMissingPathException  if the path is missing
     * @throws SerializerNotFoundException if no serializer is registered for {@code type}
     */
    public <T> @NotNull List<T> findListOf(@NotNull Class<T> type, @NotNull String path) {
        return this.deserializeList(type, path, this.findList(path));
    }

    /**
     * Like {@link #findListOf} but returns {@code def} if the path is missing.
     *
     * @param type the type of the elements
     * @param path where the list is
     * @param def  the list if the path is missing
     * @return a new list, or {@code def}
     */
    @Contract("_, _, !null -> !null")
    public <T> @Nullable List<T> listOfOr(@NotNull Class<T> type, @NotNull String path, @Nullable List<T> def) {
        final List<?> raw = this.source.list(path);
        return raw != null ? this.deserializeList(type, path, raw) : def;
    }

    private <T> List<T> deserializeList(Class<T> type, String path, List<?> raw) {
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

    // ── Record mapping ────────────────────────────────────────────────────────

    /**
     * Maps this config (or section) to an instance of the given record type.
     *
     * <p>The target type must be a record whose components are annotated with
     * {@link ConfigField} or {@link ConfigSection}.
     * Nested records are mapped recursively.
     *
     * <p>Lists must declare a concrete element type, for example
     * {@code List<String>} or {@code List<WarpPoint>}.
     *
     * @param type the record type
     * @return the record
     * @throws IllegalArgumentException    if the record structure is invalid
     * @throws ConfigMissingPathException  if a required config value is missing
     * @throws SerializerNotFoundException if no serializer is registered for a custom type
     */
    public <T> @NotNull T as(@NotNull Class<T> type) {
        return ConfigMapper.map(this, type);
    }
}
