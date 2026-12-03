package com.github.groundbreakingmc.mylib.vault.utils;

import com.github.groundbreakingmc.mylib.utils.bukkit.BukkitProviderUtils;
import lombok.experimental.UtilityClass;
import net.milkbowl.vault.chat.Chat;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicesManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Vault's chat, economy and permission providers from the services manager. A provider is kept
 * after the first lookup that finds it.
 */
@UtilityClass
@SuppressWarnings("unused")
public final class VaultUtils {

    private static @Nullable Chat chat;
    private static @Nullable Economy economy;
    private static @Nullable Permission permission;

    /**
     * Returns the Vault chat provider from the server's services manager.
     *
     * @return the provider, or {@code null} if no plugin provides it
     */
    public static @Nullable Chat getChatProvider() {
        return getChatProvider(Bukkit.getServicesManager());
    }

    /**
     * Returns the Vault chat provider from a services manager.
     *
     * @param servicesManager the services manager
     * @return the provider, or {@code null} if no plugin provides it
     */
    public static @Nullable Chat getChatProvider(@NotNull ServicesManager servicesManager) {
        if (chat != null) {
            return chat;
        }

        return (chat = BukkitProviderUtils.getProvider(servicesManager, Chat.class));
    }

    /**
     * Returns the Vault economy provider from the server's services manager.
     *
     * @return the provider, or {@code null} if no plugin provides it
     */
    public static @Nullable Economy getEconomyProvider() {
        return getEconomyProvider(Bukkit.getServicesManager());
    }

    /**
     * Returns the Vault economy provider from a services manager.
     *
     * @param servicesManager the services manager
     * @return the provider, or {@code null} if no plugin provides it
     */
    public static @Nullable Economy getEconomyProvider(@NotNull ServicesManager servicesManager) {
        if (economy != null) {
            return economy;
        }

        return (economy = BukkitProviderUtils.getProvider(servicesManager, Economy.class));
    }

    /**
     * Returns the Vault permission provider from the server's services manager.
     *
     * @return the provider, or {@code null} if no plugin provides it
     */
    public static @Nullable Permission getPermissionProvider() {
        return getPermissionProvider(Bukkit.getServicesManager());
    }

    /**
     * Returns the Vault permission provider from a services manager.
     *
     * @param servicesManager the services manager
     * @return the provider, or {@code null} if no plugin provides it
     */
    public static @Nullable Permission getPermissionProvider(@NotNull ServicesManager servicesManager) {
        if (permission != null) {
            return permission;
        }

        return (permission = BukkitProviderUtils.getProvider(servicesManager, Permission.class));
    }
}
