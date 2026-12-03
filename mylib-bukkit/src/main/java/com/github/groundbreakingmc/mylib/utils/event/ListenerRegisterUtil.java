package com.github.groundbreakingmc.mylib.utils.event;

import lombok.experimental.UtilityClass;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/**
 * Registers whole listeners with Bukkit at runtime.
 *
 * @deprecated use {@link ListenerUtils}
 */
@SuppressWarnings("unused") @UtilityClass @Deprecated
public final class ListenerRegisterUtil {

    /**
     * Registers a listener for one event through an executor.
     *
     * @param plugin          the plugin that owns the listener
     * @param listener        the listener
     * @param eventClass      the event
     * @param eventPriority   the priority
     * @param ignoreCancelled {@code true} to skip cancelled events
     * @param eventExecutor   calls the listener
     * @return {@code false} if the listener is already registered for the event with these settings
     * @deprecated use {@link ListenerUtils#register}
     */
    @Deprecated
    public static boolean register(@NotNull Plugin plugin,
                                   @NotNull Listener listener,
                                   @NotNull Class<? extends Event> eventClass,
                                   @NotNull EventPriority eventPriority,
                                   boolean ignoreCancelled,
                                   @NotNull EventExecutor eventExecutor) {
        final ListenerUtils.ListenerData listenerData = new ListenerUtils.ListenerData(eventClass, null, eventPriority, ignoreCancelled);
        final Set<ListenerUtils.ListenerData> listenerDataSet = ListenerUtils.REGISTERED.computeIfAbsent(listener, k -> new HashSet<>());

        if (!listenerDataSet.isEmpty() && listenerDataSet.contains(listenerData)) {
            return false;
        }

        plugin.getServer().getPluginManager().registerEvent(
                eventClass,
                listener,
                eventPriority,
                eventExecutor,
                plugin,
                ignoreCancelled
        );
        listenerDataSet.add(listenerData);
        return true;
    }

    /**
     * Unregisters a listener from all events.
     *
     * @param listener the listener
     * @return {@code false} if the listener was not registered through this class
     * @deprecated use {@link ListenerUtils#unregister}
     */
    @Deprecated
    public static boolean unregister(@NotNull Listener listener) {
        if (ListenerUtils.REGISTERED.remove(listener) == null) {
            return false;
        }

        HandlerList.unregisterAll(listener);
        return true;
    }

    /**
     * Parses an event priority by its name in upper case.
     *
     * @param priority the name, such as {@code HIGH}
     * @return the priority, or {@code null} if the name is unknown
     * @deprecated use {@link ListenerUtils#getEventPriority(String)}
     */
    @Deprecated
    public static @Nullable EventPriority getEventPriority(@NotNull String priority) {
        return ListenerUtils.getEventPriority(priority, null);
    }

    /**
     * Parses an event priority by its name in upper case.
     *
     * @param priority        the name, such as {@code HIGH}
     * @param defaultPriority the priority if the name is unknown
     * @return the priority, or {@code defaultPriority}
     * @deprecated use {@link ListenerUtils#getEventPriority(String, EventPriority)}
     */
    @Deprecated
    @Contract("_, !null -> !null")
    public static @Nullable EventPriority getEventPriority(@NotNull String priority, @Nullable EventPriority defaultPriority) {
        return ListenerUtils.getEventPriority(priority, defaultPriority);
    }
}
