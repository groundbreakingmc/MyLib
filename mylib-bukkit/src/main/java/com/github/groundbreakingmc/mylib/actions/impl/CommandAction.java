package com.github.groundbreakingmc.mylib.actions.impl;

import com.github.groundbreakingmc.mylib.actions.Action;
import com.github.groundbreakingmc.mylib.actions.context.ActionContext;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiFunction;

/**
 * Runs a command as the player of the context or as the console.
 *
 * @param <C> the type of context the action runs with
 */
@SuppressWarnings("unused")
public class CommandAction<C extends ActionContext> implements Action<C> {

    private final String command;
    private final boolean console;
    private final BiFunction<? super C, String, String> placeholders;

    /**
     * Creates an action that replaces {@code {player}} in the command with the name of the
     * placeholder player of the context.
     *
     * @param action  the command without the leading slash
     * @param console whether the console runs the command and not the player of the context
     */
    public CommandAction(@NotNull String action, boolean console) {
        this(action, console, CommandAction::playerName);
    }

    /**
     * Creates an action that fills the command with the plugin's own placeholders.
     *
     * @param command      the command without the leading slash
     * @param console      whether the console runs the command and not the player of the context
     * @param placeholders fills the placeholders of the command for a context
     */
    public CommandAction(@NotNull String command,
                         boolean console,
                         @NotNull BiFunction<? super C, String, String> placeholders) {
        this.command = command;
        this.console = console;
        this.placeholders = placeholders;
    }

    @Override
    public void execute(@NotNull C context) {
        final CommandSender sender = this.console ? Bukkit.getConsoleSender() : context.getPlayer();
        if (sender != null) {
            Bukkit.dispatchCommand(sender, this.placeholders.apply(context, this.command));
        }
    }

    private static String playerName(ActionContext context, String command) {
        final Player player = context.getPlaceholderPlayer() != null
                ? context.getPlaceholderPlayer()
                : context.getPlayer();

        return player != null ? command.replace("{player}", player.getName()) : command;
    }

    @Override
    public @NotNull String prefix() {
        return this.console ? "console" : "player";
    }

    @Override
    public @NotNull String rawValue() {
        return this.command;
    }
}
