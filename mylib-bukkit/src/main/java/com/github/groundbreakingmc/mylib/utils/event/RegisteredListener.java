package com.github.groundbreakingmc.mylib.utils.event;

import com.google.common.collect.Sets;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Method;
import java.util.Set;

/**
 * A registration of one listener method that can register and unregister itself.
 */
@SuppressWarnings("unused") @ApiStatus.Experimental
public class RegisteredListener extends org.bukkit.plugin.RegisteredListener {

    private final Class<? extends Event> eventClass;
    private final Method executeMethod;

    /**
     * Creates a registration. It does not register anything yet.
     *
     * @param plugin          the plugin that owns the listener
     * @param listener        the listener
     * @param eventClass      the event the method takes
     * @param executeMethod   the method
     * @param executor        calls the method
     * @param priority        the priority
     * @param ignoreCancelled {@code true} to skip cancelled events
     */
    public RegisteredListener(@NotNull Plugin plugin,
                              @NotNull Listener listener,
                              @NotNull Class<? extends Event> eventClass,
                              @NotNull Method executeMethod,
                              @NotNull EventExecutor executor,
                              @NotNull EventPriority priority,
                              boolean ignoreCancelled) {
        super(listener, executor, priority, plugin, ignoreCancelled);

        this.eventClass = eventClass;
        this.executeMethod = executeMethod;
    }

    /**
     * Registers the method for its event.
     *
     * @return {@code false} if the method is already registered
     * @throws RuntimeException if the method does not take exactly one event
     * @throws org.bukkit.plugin.IllegalPluginAccessException if the event has no handler list
     */
    @ApiStatus.Experimental
    public boolean register() {
        final Class<?> checkClass;
        if (this.executeMethod.getParameterCount() != 1
                || !Event.class.isAssignableFrom(checkClass = this.executeMethod.getParameterTypes()[0])) {
            throw new RuntimeException("Attempted to register an invalid EventHandler method signature \""
                    + this.executeMethod.toGenericString()
                    + "\" in "
                    + super.getListener().getClass()
            );
        }

        final Class<? extends Event> eventClass = checkClass.asSubclass(Event.class);

        final ListenerUtils.ListenerData listenerData = new ListenerUtils.ListenerData(eventClass,
                this.executeMethod.getName(),
                super.getPriority(),
                super.isIgnoringCancelled()
        );

        final Set<ListenerUtils.ListenerData> listenerDataSet = ListenerUtils.REGISTERED.get(super.getListener());
        if (listenerDataSet == null) {
            ListenerUtils.REGISTERED.put(super.getListener(), Sets.newHashSet(listenerData));
        } else if (listenerDataSet.isEmpty() || !listenerDataSet.add(listenerData)) {
            return false;
        }

        ListenerUtils.getEventListeners(eventClass).register(this);
        return true;
    }

    /**
     * Unregisters the method.
     *
     * @return {@code false} if the method was not registered
     */
    @ApiStatus.Experimental
    public boolean unregister() {
        final Set<ListenerUtils.ListenerData> listenerDataSet = ListenerUtils.REGISTERED.get(super.getListener());
        if (listenerDataSet != null
                && !listenerDataSet.isEmpty()
                && listenerDataSet.removeIf(next -> next.equals(this.eventClass, this.executeMethod.getName()))) {
            ListenerUtils.getEventListeners(this.eventClass).unregister(this);
            return true;
        }

        return false;
    }

}
