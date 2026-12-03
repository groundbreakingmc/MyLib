package com.github.groundbreakingmc.mylib.actions.services;

import com.github.groundbreakingmc.mylib.actions.Action;
import com.github.groundbreakingmc.mylib.actions.context.impl.ExtendedContext;
import com.github.groundbreakingmc.mylib.actions.exception.ActionParseException;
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

    @Test
    void namesAreWrittenInTheStyleOfTheService() {
        final var brackets = new ActionService<ExtendedContext>();
        assertTrue(brackets.register("fly", value -> new Named("fly", value)));
        assertFalse(brackets.register("FLY", value -> new Named("refused", value)));
        assertEquals("up", brackets.parse("[fly] up").rawValue());
        assertNotNull(brackets.byName("fly"));

        final var colons = new ActionService<ExtendedContext>(name -> name + ':');
        colons.register("fly", value -> new Named("fly", value));
        assertEquals("up", colons.parse("fly: up").rawValue());
        assertNull(colons.fromString("[fly] up"));
    }

    @Test
    void parseTellsWhatIsWrong() {
        final var service = new ActionService<ExtendedContext>();
        service.register("money", value -> new Named("money", Integer.toString(Integer.parseInt(value))));

        final var unknown = assertThrows(ActionParseException.class, () -> service.parse("[fly] up"));
        assertEquals("Unknown action '[fly] up'", unknown.getMessage());

        final var wrong = assertThrows(ActionParseException.class, () -> service.parse("[money] lots"));
        assertTrue(wrong.getMessage().startsWith("Wrong action '[money] lots': "), wrong.getMessage());
        assertInstanceOf(NumberFormatException.class, wrong.getCause());
    }

    @Test
    void anActionOutOfALambdaRuns() {
        final boolean[] ran = {false};
        final Action<ExtendedContext> action = Action.of("fly", "up", context -> ran[0] = true);
        action.execute(new ExtendedContext(null));

        assertTrue(ran[0]);
        assertEquals("fly", action.prefix());
        assertEquals("up", action.rawValue());
    }
}
