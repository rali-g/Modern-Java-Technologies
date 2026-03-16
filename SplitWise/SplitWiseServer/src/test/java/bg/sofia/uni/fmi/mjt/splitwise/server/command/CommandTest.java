package bg.sofia.uni.fmi.mjt.splitwise.server.command;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandTest {

    @Test
    void testCommandCreation() {
        Command command = new Command("register", new String[] { "alice", "password" });

        assertEquals("register", command.command());
        assertArrayEquals(new String[] { "alice", "password" }, command.arguments());
    }

    @Test
    void testCommandWithNoArguments() {
        Command command = new Command("help", new String[] {});

        assertEquals("help", command.command());
        assertEquals(0, command.arguments().length);
    }
}

