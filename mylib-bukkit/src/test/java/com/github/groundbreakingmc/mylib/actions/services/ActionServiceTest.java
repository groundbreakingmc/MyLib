package com.github.groundbreakingmc.mylib.actions.services;

import com.github.groundbreakingmc.mylib.actions.Action;
import com.github.groundbreakingmc.mylib.actions.context.impl.ExtendedContext;
import com.github.groundbreakingmc.mylib.actions.factories.ActionCreator;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class ActionServiceTest {

    private record Named(String prefix, String rawValue) implements Action<ExtendedContext> {
        @Override
        public void execute(@NotNull ExtendedContext context) {
        }
    }

    private static ActionCreator<ExtendedContext> creator(String prefix, String name) {
        return new ActionCreator<>(prefix, value -> new Named(name, value));
    }

    @Test
    void overridingReplacesTheCreatorOfThePrefix() {
        final var service = new ActionService<ExtendedContext>();
        assertTrue(service.register(creator("[title]", "old"), false));
        assertFalse(service.register(creator("[TITLE]", "refused"), false));
        assertTrue(service.register(creator("[Title]", "new"), true));

        assertEquals("new", service.fromString("[title] Hi").prefix());
        assertEquals("new", service.byPrefix("[TITLE]").createFromRaw("Hi").prefix());
    }

    @Test
    void theLongestPrefixWins() {
        final var service = new ActionService<ExtendedContext>();
        service.register(creator("title", "title"), false);
        service.register(creator("titleall", "titleall"), false);

        assertEquals("titleall", service.fromString("titleall Hi").prefix());
        assertEquals("title", service.fromString("title Hi").prefix());
        assertEquals("Hi", service.fromString("TITLE   Hi ").rawValue());
    }

    @Test
    void anUnknownActionIsNull() {
        assertNull(new ActionService<ExtendedContext>().fromString("[fly] up"));
    }
}
