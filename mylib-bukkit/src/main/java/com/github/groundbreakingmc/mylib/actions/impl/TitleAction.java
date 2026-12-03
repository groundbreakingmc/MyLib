package com.github.groundbreakingmc.mylib.actions.impl;

import com.github.groundbreakingmc.mylib.actions.Action;
import com.github.groundbreakingmc.mylib.actions.context.ActionContext;
import com.github.groundbreakingmc.mylib.colorizer.ComponentColorizer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.util.Ticks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.function.Function;

/**
 * Shows a title to the player of the context. It is written as
 * {@code title;subtitle;fade-in;stay;fade-out}: all but the title may be left out, and the times
 * are in ticks.
 *
 * @param <C> the type of context the action runs with
 */
@SuppressWarnings("unused")
public final class TitleAction<C extends ActionContext> implements Action<C> {

    private final String rawValue;
    private final Function<? super C, Component> title;
    private final Function<? super C, Component> subtitle;
    private final Title.Times times;

    /**
     * Creates an action that colors the texts and fills {@code {player}}, and {@code {prefix}} and
     * {@code {suffix}} from Vault.
     *
     * @param action    the value as the config has it, {@code title;subtitle;fade-in;stay;fade-out}
     * @param colorizer colors the texts
     * @throws NumberFormatException if a time is not a whole number
     */
    public TitleAction(@NotNull String action, @NotNull ComponentColorizer colorizer) {
        this(action, action.split(";"), colorizer, new PlayerPlaceholders(colorizer));
    }

    private TitleAction(String action, String[] params, ComponentColorizer colorizer, PlayerPlaceholders placeholders) {
        this(
                action,
                placeholders.filling(colorizer.colorize(params[0])),
                placeholders.filling(params.length > 1 ? colorizer.colorize(params[1]) : Component.empty()),
                times(params, 2)
        );
    }

    /**
     * Creates an action from ready texts that fills {@code {player}}, and {@code {prefix}} and
     * {@code {suffix}} from Vault.
     *
     * @param title     the title
     * @param subtitle  the subtitle
     * @param times     how long the title fades in, stays and fades out
     * @param colorizer writes the texts back as text and colors the Vault prefix and suffix
     */
    public TitleAction(@NotNull Component title,
                       @NotNull Component subtitle,
                       @NotNull Title.Times times,
                       @NotNull ComponentColorizer colorizer) {
        this(
                colorizer.toRaw(title) + ";" + colorizer.toRaw(subtitle) + ";"
                        + ticks(times.fadeIn()) + ";" + ticks(times.stay()) + ";" + ticks(times.fadeOut()),
                new PlayerPlaceholders(colorizer).filling(title),
                new PlayerPlaceholders(colorizer).filling(subtitle),
                times
        );
    }

    /**
     * Creates an action whose texts the plugin renders itself, with its own text format and
     * placeholders. {@link #times(String[], int)} reads the times of such a title.
     *
     * @param rawValue the value as the config has it
     * @param title    renders the title for a context
     * @param subtitle renders the subtitle for a context
     * @param times    how long the title fades in, stays and fades out
     */
    public TitleAction(@NotNull String rawValue,
                       @NotNull Function<? super C, Component> title,
                       @NotNull Function<? super C, Component> subtitle,
                       @NotNull Title.Times times) {
        this.rawValue = rawValue;
        this.title = title;
        this.subtitle = subtitle;
        this.times = times;
    }

    /**
     * Reads the times of a title from the parts of its value: fade-in, stay and fade-out in ticks.
     * The parts that are missing are 10, 40 and 10.
     *
     * @param params the value of the action, split by {@code ;}
     * @param from   the index of the fade-in time, 2 in {@code title;subtitle;fade-in;stay;fade-out}
     * @return the times
     * @throws NumberFormatException if a time is not a whole number
     */
    public static @NotNull Title.Times times(@NotNull String @NotNull [] params, int from) {
        final Duration in = Ticks.duration(params.length > from ? Integer.parseInt(params[from].trim()) : 10);
        final Duration stay = Ticks.duration(params.length > from + 1 ? Integer.parseInt(params[from + 1].trim()) : 40);
        final Duration out = Ticks.duration(params.length > from + 2 ? Integer.parseInt(params[from + 2].trim()) : 10);
        return Title.Times.times(in, stay, out);
    }

    @Override
    public void execute(@NotNull C context) {
        final Player player = context.getPlayer();
        if (player != null) {
            player.showTitle(Title.title(this.title.apply(context), this.subtitle.apply(context), this.times));
        }
    }

    @Override
    public @NotNull String prefix() {
        return "title";
    }

    @Override
    public @NotNull String rawValue() {
        return this.rawValue;
    }

    /**
     * The times are written in ticks, as they are read.
     */
    private static long ticks(Duration duration) {
        return duration.toMillis() / Ticks.SINGLE_TICK_DURATION_MS;
    }
}
