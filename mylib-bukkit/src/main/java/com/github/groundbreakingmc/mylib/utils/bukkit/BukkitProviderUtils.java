package com.github.groundbreakingmc.mylib.utils.bukkit;

import lombok.experimental.UtilityClass;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicesManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Reads service providers from a Bukkit services manager.
 */
@UtilityClass
public final class BukkitProviderUtils {

    /**
     * Returns the highest-priority provider registered for a service.
     *
     * @param servicesManager the services manager to read from
     * @param clazz           the service class
     * @param <T>             the service type
     * @return the provider, or {@code null} if none is registered
     */
    public static <T> @Nullable T getProvider(@NotNull ServicesManager servicesManager, @NotNull Class<T> clazz) {
        final RegisteredServiceProvider<T> provider = servicesManager.getRegistration(clazz);
        return provider != null ? provider.getProvider() : null;
    }
}
