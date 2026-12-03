package com.github.groundbreakingmc.mylib.actions.impl;

import com.github.groundbreakingmc.mylib.actions.context.ActionContext;
import com.github.groundbreakingmc.mylib.colorizer.ComponentColorizer;
import com.github.groundbreakingmc.mylib.vault.utils.VaultUtils;
import net.kyori.adventure.text.Component;
import net.milkbowl.vault.chat.Chat;
import org.bukkit.entity.Player;

import java.util.function.Function;

/**
 * The placeholders the text actions fill when they are given a text and not a function:
 * {@code {player}}, and {@code {prefix}} and {@code {suffix}} from Vault.
 */
final class PlayerPlaceholders {

    private final ComponentColorizer colorizer;
    private final Chat vaultChat;

    PlayerPlaceholders(ComponentColorizer colorizer) {
        this.colorizer = colorizer;
        this.vaultChat = VaultUtils.getChatProvider();
    }

    /** Fills a text for the placeholder player of each context, or leaves it as it is when there is none. */
    <C extends ActionContext> Function<C, Component> filling(Component text) {
        return context -> {
            final Player player = context.getPlaceholderPlayer() != null
                    ? context.getPlaceholderPlayer()
                    : context.getPlayer();
            return player == null ? text : this.fill(text, player);
        };
    }

    private Component fill(Component text, Player player) {
        Component result = text;

        if (this.vaultChat != null) {
            final Component prefix = this.colorizer.colorize(this.vaultChat.getPlayerPrefix(player));
            final Component suffix = this.colorizer.colorize(this.vaultChat.getPlayerSuffix(player));
            result = result.replaceText((builder) -> builder
                    .match("\\{prefix}")
                    .replacement(prefix)
            ).replaceText((builder) -> builder
                    .match("\\{suffix}")
                    .replacement(suffix)
            );
        }

        return result.replaceText((builder) -> builder
                .match("\\{player}")
                .replacement(player.displayName())
        );
    }
}
