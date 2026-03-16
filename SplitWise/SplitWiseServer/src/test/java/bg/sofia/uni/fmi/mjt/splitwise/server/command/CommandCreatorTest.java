package bg.sofia.uni.fmi.mjt.splitwise.server.command;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandCreatorTest {

    @Test
    void testNewCommand() {
        Command command = CommandCreator.newCommand("register alice password123");

        assertEquals("register", command.command());
        assertArrayEquals(new String[] { "alice", "password123" }, command.arguments());
    }

    @Test
    void testNewCommandWithNoArguments() {
        Command command = CommandCreator.newCommand("help");

        assertEquals("help", command.command());
        assertEquals(0, command.arguments().length);
    }

    @Test
    void testNewCommandWithSingleArgument() {
        Command command = CommandCreator.newCommand("add-friend alice");

        assertEquals("add-friend", command.command());
        assertArrayEquals(new String[] { "alice" }, command.arguments());
    }

    @Test
    void testNewCommandWithQuotes() {
        Command command = CommandCreator.newCommand("split 100 bob \"dinner at restaurant\"");

        assertEquals("split", command.command());
        assertArrayEquals(new String[] { "100", "bob", "dinner at restaurant" }, command.arguments());
    }

    @Test
    void testNewCommandWithMultipleQuotedArguments() {
        Command command = CommandCreator.newCommand("create-group \"My Group\" alice bob");

        assertEquals("create-group", command.command());
        assertArrayEquals(new String[] { "My Group", "alice", "bob" }, command.arguments());
    }

    @Test
    void testNewCommandWithQuotesInMiddle() {
        Command command = CommandCreator.newCommand("split-group 150 \"Weekend Trip\" shared expenses");

        assertEquals("split-group", command.command());
        assertArrayEquals(new String[] { "150", "Weekend Trip", "shared", "expenses" }, command.arguments());
    }

    @Test
    void testNewCommandWithEmptyQuotes() {
        Command command = CommandCreator.newCommand("create-group \"\" alice bob");

        assertEquals("create-group", command.command());
        assertArrayEquals(new String[] { "", "alice", "bob" }, command.arguments());
    }

    @Test
    void testNewCommandWithMultipleSpaces() {
        Command command = CommandCreator.newCommand("login    alice    password");

        assertEquals("login", command.command());
        assertTrue(command.arguments().length >= 2);
    }
}



