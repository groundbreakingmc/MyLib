package com.github.groundbreakingmc.mylib.actions.services;

import com.github.groundbreakingmc.mylib.actions.Action;
import com.github.groundbreakingmc.mylib.actions.context.ActionContext;
import com.github.groundbreakingmc.mylib.actions.factories.ActionCreator;
import com.github.groundbreakingmc.mylib.actions.impl.*;
import com.github.groundbreakingmc.mylib.colorizer.ComponentColorizer;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Central service for managing and creating actions from string representations.
 * <p>
 * This service maintains a registry of {@link ActionCreator} instances that can parse
 * action strings and create corresponding {@link Action} objects. Actions are identified
 * by their prefix (e.g., "message:", "sound:", "command:").
 * <p>
 * Example usage:
 * <pre>
 * ActionService&lt;PlayerContext&gt; service = new ActionService&lt;&gt;();
 * service.registerDefaultActions(colorizer);
 *
 * Action action = service.fromString("message: Hello World");
 * if (action != null) {
 *     action.execute(context);
 * }
 * </pre>
 * <p>
 * The service supports:
 * <ul>
 *   <li>Registering custom action creators</li>
 *   <li>Parsing action strings by prefix matching</li>
 *   <li>Overriding existing actions</li>
 *   <li>Case-insensitive prefix matching</li>
 * </ul>
 *
 * @param <C> the type of context required by actions in this service
 * @author groundbreakingmc
 * @see Action
 * @see ActionCreator
 * @see ActionContext
 * @since 1.0.0
 */
@SuppressWarnings("unused")
public class ActionService<C extends ActionContext> {

    /** The creators by their prefixes in lower case, so that a prefix has one creator. */
    private final Map<String, ActionCreator<C>> actions = new LinkedHashMap<>();

    /**
     * Registers a new action creator in the service.
     * <p>
     * The action creator will be used to parse action strings that start with
     * its prefix (case-insensitive). If an action with the same prefix already
     * exists, the behavior depends on the {@code override} parameter.
     * <p>
     * Example:
     * <pre>
     * service.register(new ActionCreator&lt;&gt;() {
     *     public String getPrefix() { return "custom:"; }
     *     public Action create(String action) {
     *         return new CustomAction(action.substring(7));
     *     }
     * }, false);
     * </pre>
     *
     * @param actionCreator the action creator to register, must not be null
     * @param override      if true, replaces any existing action with the same prefix;
     *                      if false, registration fails if prefix already exists
     * @return true if the action was successfully registered, false if a conflict
     * occurred and override was false
     */
    public boolean register(@NotNull ActionCreator<C> actionCreator, boolean override) {
        final String key = actionCreator.prefix().toLowerCase(Locale.ROOT);
        if (override) {
            this.actions.put(key, actionCreator);
            return true;
        }

        return this.actions.putIfAbsent(key, actionCreator) == null;
    }

    /**
     * Parses an action string and creates the corresponding Action instance.
     * <p>
     * This method searches through all registered action creators and finds the one
     * whose prefix matches the beginning of the action string (case-insensitive). If
     * several prefixes match, as {@code title} and {@code titleall} do, the longest wins.
     * The matching creator is then used to create the Action object.
     * <p>
     * Example:
     * <pre>
     * Action action1 = service.fromString("message: Hello World");
     * Action action2 = service.fromString("sound: minecraft:entity.experience_orb.pickup;1.0;1.0");
     * Action action3 = service.fromString("console: give {player} diamond 1");
     * </pre>
     *
     * @param action the action string to parse, must not be null
     * @return the created Action instance, or null if no matching prefix was found
     */
    @Nullable
    public Action<C> fromString(@NotNull String action) {
        ActionCreator<C> creator = null;
        for (final ActionCreator<C> target : this.actions.values()) {
            if (StringUtil.startsWithIgnoreCase(action, target.prefix())
                    && (creator == null || target.prefix().length() > creator.prefix().length())) {
                creator = target;
            }
        }

        return creator == null ? null : creator.create(action);
    }

    /**
     * Parses a collection of action strings and returns a list of Action instances.
     * Strings that do not match any registered prefix are silently skipped.
     *
     * @param rawActions the collection of raw action strings
     * @return an immutable list of parsed actions (never null, may be empty)
     */
    @NotNull
    public List<Action<C>> parseAll(@NotNull Collection<String> rawActions) {
        final List<Action<C>> result = new ArrayList<>(rawActions.size());
        for (final String raw : rawActions) {
            final Action<C> action = this.fromString(raw);
            if (action != null) {
                result.add(action);
            }
        }
        return List.copyOf(result);
    }

    /**
     * Retrieves a registered {@link ActionCreator} by its prefix.
     * <p>
     * The lookup is performed using case-insensitive comparison.
     * <p>
     * Example:
     * <pre>
     * ActionCreator&lt;PlayerContext&gt; creator =
     *     service.getByPrefix("[message]");
     * </pre>
     *
     * @param prefix the prefix to search for, must not be null
     * @return the matching {@link ActionCreator}, or {@code null}
     * if no creator with the given prefix is registered
     * @see ActionCreator#prefix()
     */
    @Nullable
    public ActionCreator<C> byPrefix(@NotNull String prefix) {
        return this.actions.get(prefix.toLowerCase(Locale.ROOT));
    }

    /**
     * Registers default action creators for common action types.
     * <p>
     * This method registers the following built-in actions:
     * <ul>
     *   <li><b>[message]</b> - Sends a message to the player</li>
     *   <li><b>[broadcast]</b> - Broadcasts a message to all players</li>
     *   <li><b>[player]</b> - Executes a command as the player</li>
     *   <li><b>[console]</b> - Executes a command as console</li>
     *   <li><b>[title]</b> - Shows a title to the player</li>
     *   <li><b>[sound]</b> - Plays a sound to the player</li>
     *   <li><b>[effect]</b> - Applies a potion effect to the player</li>
     * </ul>
     * <p>
     * All existing actions will be overridden by default actions.
     *
     * @param colorizer the colorizer to use for message and title actions
     */
    public void registerDefaultActions(@NotNull ComponentColorizer colorizer) {
        this.register(new ActionCreator<>("[message]", action -> {
            return new MessageAction<>(action, colorizer, false);
        }), true);

        this.register(new ActionCreator<>("[broadcast]", action -> {
            return new MessageAction<>(action, colorizer, true);
        }), true);

        this.register(new ActionCreator<>("[player]", action -> {
            return new CommandAction<>(action, false);
        }), true);

        this.register(new ActionCreator<>("[console]", action -> {
            return new CommandAction<>(action, true);
        }), true);

        this.register(new ActionCreator<>("[title]", action -> {
            return new TitleAction<>(action, colorizer);
        }), true);

        this.register(new ActionCreator<>("[sound]", SoundAction::new), true);
        this.register(new ActionCreator<>("[effect]", EffectAction::new), true);
    }
}
