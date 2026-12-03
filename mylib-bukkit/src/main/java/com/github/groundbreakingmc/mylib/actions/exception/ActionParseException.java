package com.github.groundbreakingmc.mylib.actions.exception;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Thrown when a text is no action: nothing is registered for its prefix, or its value is wrong.
 * The message tells which of the two, so it can be shown next to the place of the text in a config.
 */
public class ActionParseException extends IllegalArgumentException {

    /**
     * Creates the exception.
     *
     * @param message what is wrong with the text
     * @param cause   what the action threw while it read its value, or {@code null}
     */
    public ActionParseException(@NotNull String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
