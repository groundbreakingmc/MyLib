package com.github.groundbreakingmc.mylib.command;

import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * A command whose name and aliases come from the config, registered at runtime with
 * {@link CommandRuntimeUtils}. On reload the command is registered again only when its names changed;
 * otherwise it only takes the new executor.
 *
 * <p>The configured names win over commands that already have them: the server owner chose them.
 * Those commands get the names back when the binding is removed or renamed.
 */
public final class CommandBinding {

    private final Plugin plugin;
    private @Nullable List<String> names;
    private @Nullable PluginCommand registered;

    /**
     * Creates an unregistered binding.
     *
     * @param plugin the plugin that owns the command
     */
    public CommandBinding(@NotNull Plugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Registers the command under these names, replacing the previous registration if the names
     * changed. An empty list unregisters it.
     *
     * @param names    the command name followed by its aliases, as written in the config
     * @param executor runs the command and completes its arguments
     */
    public void bind(@NotNull List<String> names, @NotNull TabExecutor executor) {
        final List<String> normalized = names.stream()
                .map(name -> name.trim().toLowerCase(Locale.ROOT))
                .filter(name -> !name.isEmpty())
                .distinct()
                .toList();
        if (this.registered != null && normalized.equals(this.names)) {
            this.registered.setExecutor(executor);
            this.registered.setTabCompleter(executor);
            return;
        }

        this.unbind();
        if (normalized.isEmpty()) return;
        this.registered = CommandRuntimeUtils.registerOverriding(this.plugin, normalized, executor);
        this.names = normalized;
    }

    /**
     * Unregisters the command, if it is registered.
     */
    public void unbind() {
        if (this.registered != null) CommandRuntimeUtils.unregisterCommand(this.registered);
        this.registered = null;
        this.names = null;
    }
}
