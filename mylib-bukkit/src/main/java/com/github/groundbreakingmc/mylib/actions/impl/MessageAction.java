package com.github.groundbreakingmc.mylib.actions.impl;

import com.github.groundbreakingmc.mylib.actions.Action;
import com.github.groundbreakingmc.mylib.actions.context.ActionContext;
import com.github.groundbreakingmc.mylib.colorizer.ComponentColorizer;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

/**
 * Sends a chat message to the player of the context, or to everyone online.
 *
 * @param <C> the type of context the action runs with
 */
@SuppressWarnings("unused")
public final class MessageAction<C extends ActionContext> implements Action<C> {

    private final String rawValue;
    private final Function<? super C, Component> message;
    private final boolean broadcast;

    /**
     * Creates an action that colors the message and fills {@code {player}}, and {@code {prefix}} and
     * {@code {suffix}} from Vault.
     *
     * @param message   the message as the config has it
     * @param colorizer colors the message
     * @param broadcast whether everyone online gets the message
     */
    public MessageAction(@NotNull String message, @NotNull ComponentColorizer colorizer, boolean broadcast) {
        this(message, new PlayerPlaceholders(colorizer).filling(colorizer.colorize(message)), broadcast);
    }

    /**
     * Creates an action from a ready message that fills {@code {player}}, and {@code {prefix}} and
     * {@code {suffix}} from Vault.
     *
     * @param message   the message
     * @param colorizer writes the message back as text and colors the Vault prefix and suffix
     * @param broadcast whether everyone online gets the message
     */
    public MessageAction(@NotNull Component message, @NotNull ComponentColorizer colorizer, boolean broadcast) {
        this(colorizer.toRaw(message), new PlayerPlaceholders(colorizer).filling(message), broadcast);
    }

    /**
     * Creates an action whose message the plugin renders itself, with its own text format and
     * placeholders.
     *
     * @param rawValue  the message as the config has it
     * @param message   renders the message for a context
     * @param broadcast whether everyone online gets the message
     */
    public MessageAction(@NotNull String rawValue, @NotNull Function<? super C, Component> message, boolean broadcast) {
        this.rawValue = rawValue;
        this.message = message;
        this.broadcast = broadcast;
    }

    @Override
    public void execute(@NotNull C context) {
        final Player player = context.getPlayer();
        if (this.broadcast) {
            final Component message = this.message.apply(context);
            for (final Player target : Bukkit.getOnlinePlayers()) {
                target.sendMessage(message);
            }
        } else if (player != null) {
            player.sendMessage(this.message.apply(context));
        }
    }

    @Override
    public @NotNull String prefix() {
        return this.broadcast ? "broadcast" : "message";
    }

    @Override
    public @NotNull String rawValue() {
        return this.rawValue;
    }
}
