package com.github.groundbreakingmc.mylib.actions;

import com.github.groundbreakingmc.mylib.actions.context.ActionContext;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * Represents an executable action that performs a task using the provided context.
 *
 * @param <C> the type of context required for execution
 */
public interface Action<C extends ActionContext> {

    /**
     * Executes the action using the specified context.
     *
     * @param context the context required for this action
     */
    void execute(@NotNull C context);

    /**
     * Returns the prefix of this action (e.g., "message", "title").
     *
     * @return the prefix
     */
    @NotNull String prefix();

    /**
     * Returns the raw value without a prefix (e.g., "Hello world", "sound;1;2").
     *
     * @return the value
     */
    @NotNull String rawValue();

    /**
     * Creates an action out of what it does, for actions that need no class of their own.
     *
     * @param prefix   the prefix of the action, such as {@code "lightning"}
     * @param rawValue the value of the action as the config has it
     * @param executor what the action does with a context
     * @param <C>      the type of context required for execution
     * @return the action
     */
    static <C extends ActionContext> @NotNull Action<C> of(@NotNull String prefix,
                                                             @NotNull String rawValue,
                                                             @NotNull Consumer<? super C> executor) {
        return new Action<>() {
            @Override
            public void execute(@NotNull C context) {
                executor.accept(context);
            }

            @Override
            public @NotNull String prefix() {
                return prefix;
            }

            @Override
            public @NotNull String rawValue() {
                return rawValue;
            }
        };
    }
}
