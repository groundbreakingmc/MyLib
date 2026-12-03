package com.github.groundbreakingmc.mylib.vault.utils;

import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.platform.PlayerAdapter;
import net.milkbowl.vault.chat.Chat;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Reads players' prefixes and suffixes from Vault's chat provider, or straight from LuckPerms when
 * LuckPerms is that provider or there is no Vault. The providers are found once, by {@link #detect(Server)}.
 *
 * <p>LuckPerms' Vault provider builds new query options for every call: it looks the player up,
 * checks the operator list and creates an options object. LuckPerms' player adapter reuses the
 * options LuckPerms keeps with the player and reaches the same meta cache. LuckPerms' Vault-only
 * settings, {@code use-vault-server} and {@code vault-include-global}, therefore do not apply;
 * its general {@code include-global} family of settings applies, as for permission checks.
 */
public final class PlayerMeta {

    private final @Nullable Chat chat;
    private final @Nullable LuckPermsMeta luckPerms;

    private PlayerMeta(@Nullable Chat chat, @Nullable LuckPermsMeta luckPerms) {
        this.chat = chat;
        this.luckPerms = luckPerms;
    }

    /**
     * Finds the providers installed on the server.
     *
     * @param server the server
     * @return the meta reader, which reads nothing if neither Vault's chat provider nor LuckPerms is installed
     */
    public static @NotNull PlayerMeta detect(@NotNull Server server) {
        final var plugins = server.getPluginManager();
        final Chat chat = plugins.getPlugin("Vault") != null
                ? server.getServicesManager().load(Chat.class)
                : null;
        final boolean luckPerms = plugins.getPlugin("LuckPerms") != null
                && (chat == null || "LuckPerms".equals(chat.getName()));
        return luckPerms ? new PlayerMeta(null, new LuckPermsMeta()) : new PlayerMeta(chat, null);
    }

    /**
     * Tells whether prefixes and suffixes can be read.
     *
     * @return {@code true} if a provider was found
     */
    public boolean available() {
        return this.luckPerms != null || this.chat != null;
    }

    /**
     * Returns a player's raw prefix.
     *
     * @param player an online player
     * @return the prefix, empty if there is none or no provider
     */
    public @NotNull String prefix(@NotNull Player player) {
        final String prefix;
        if (this.luckPerms != null) {
            prefix = this.luckPerms.prefix(player);
        } else if (this.chat != null) {
            prefix = this.chat.getPlayerPrefix(player);
        } else {
            prefix = null;
        }
        return prefix == null ? "" : prefix;
    }

    /**
     * Returns a player's raw suffix.
     *
     * @param player an online player
     * @return the suffix, empty if there is none or no provider
     */
    public @NotNull String suffix(@NotNull Player player) {
        final String suffix;
        if (this.luckPerms != null) {
            suffix = this.luckPerms.suffix(player);
        } else if (this.chat != null) {
            suffix = this.chat.getPlayerSuffix(player);
        } else {
            suffix = null;
        }
        return suffix == null ? "" : suffix;
    }

    /**
     * A class of its own so that LuckPerms' API is loaded only when LuckPerms is installed.
     */
    private static final class LuckPermsMeta {

        private final PlayerAdapter<Player> players = LuckPermsProvider.get().getPlayerAdapter(Player.class);

        private @Nullable String prefix(@NotNull Player player) {
            return this.players.getMetaData(player).getPrefix();
        }

        private @Nullable String suffix(@NotNull Player player) {
            return this.players.getMetaData(player).getSuffix();
        }
    }
}
