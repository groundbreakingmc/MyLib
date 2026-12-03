package com.github.groundbreakingmc.mylib.actions.impl;

import com.github.groundbreakingmc.mylib.actions.Action;
import com.github.groundbreakingmc.mylib.actions.context.ActionContext;
import com.github.groundbreakingmc.mylib.colorizer.ComponentColorizer;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

/**
 * Shows a text above the hotbar of the player of the context.
 *
 * @param <C> the type of context the action runs with
 */
@SuppressWarnings("unused")
public final class ActionbarAction<C extends ActionContext> implements Action<C> {

    private final String rawValue;
    private final Function<? super C, Component> text;

    /**
     * Creates an action that colors the text and fills {@code {player}}, and {@code {prefix}} and
     * {@code {suffix}} from Vault.
     *
     * @param text      the text as the config has it
     * @param colorizer colors the text
     */
    public ActionbarAction(@NotNull String text, @NotNull ComponentColorizer colorizer) {
        this(text, new PlayerPlaceholders(colorizer).filling(colorizer.colorize(text)));
    }

    /**
     * Creates an action whose text the plugin renders itself, with its own text format and
     * placeholders.
     *
     * @param rawValue the text as the config has it
     * @param text     renders the text for a context
     */
    public ActionbarAction(@NotNull String rawValue, @NotNull Function<? super C, Component> text) {
        this.rawValue = rawValue;
        this.text = text;
    }

    @Override
    public void execute(@NotNull C context) {
        final Player player = context.getPlayer();
        if (player != null) {
            player.sendActionBar(this.text.apply(context));
        }
    }

    @Override
    public @NotNull String prefix() {
        return "actionbar";
    }

    @Override
    public @NotNull String rawValue() {
        return this.rawValue;
    }
}
