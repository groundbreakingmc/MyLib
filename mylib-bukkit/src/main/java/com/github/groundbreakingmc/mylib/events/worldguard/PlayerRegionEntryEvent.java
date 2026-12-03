package com.github.groundbreakingmc.mylib.events.worldguard;

import com.google.common.collect.ImmutableSet;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * Called when a player enters WorldGuard regions. Cancelling it stops the move. Fired by
 * {@link RegionWatcher} after it is registered.
 */
@SuppressWarnings("unused")
public class PlayerRegionEntryEvent extends PlayerEvent implements Cancellable {

    public static final HandlerList HANDLERS;

    private final LocalPlayer localPlayer;
    private final Set<ProtectedRegion> regions;

    private boolean canceled;

    /**
     * Creates the event.
     *
     * @param who     the WorldGuard player
     * @param regions the regions the player enters
     */
    public PlayerRegionEntryEvent(@NotNull LocalPlayer who, @NotNull Set<ProtectedRegion> regions) {
        super(BukkitAdapter.adapt(who));

        this.localPlayer = who;
        this.regions = ImmutableSet.copyOf(regions);
    }

    /**
     * Returns the player as WorldGuard sees it.
     *
     * @return the WorldGuard player
     */
    public @NotNull LocalPlayer getLocalPlayer() {
        return localPlayer;
    }

    /**
     * Returns the regions the player enters.
     *
     * @return an unmodifiable set of the regions
     */
    public @NotNull Set<ProtectedRegion> getRegions() {
        return regions;
    }

    @Override
    public boolean isCancelled() {
        return canceled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        canceled = cancel;
    }

    /**
     * Returns the handlers of this event, as Bukkit requires.
     *
     * @return the handlers
     */
    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    static {
        HANDLERS = new HandlerList();
    }
}
