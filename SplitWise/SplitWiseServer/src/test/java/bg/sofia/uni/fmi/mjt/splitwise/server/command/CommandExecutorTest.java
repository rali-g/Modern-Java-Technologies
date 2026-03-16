package bg.sofia.uni.fmi.mjt.splitwise.server.command;

import bg.sofia.uni.fmi.mjt.splitwise.exception.GroupAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.splitwise.exception.UserAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.splitwise.exception.UserNotFoundException;
import bg.sofia.uni.fmi.mjt.splitwise.server.command.CommandExecutor.ClientCommandResult;
import bg.sofia.uni.fmi.mjt.splitwise.service.SplitWiseService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommandExecutorTest {

    @Mock
    private SplitWiseService service;

    private CommandExecutor executor;

    @BeforeEach
    void setUp() {
        executor = new CommandExecutor(service);
    }

    @Test
    void testRegister() {
        Command command = new Command("register", new String[] { "alice", "password123" });
        ClientCommandResult result = executor.execute(command, null);

        verify(service).register("alice", "password123");
        assertTrue(result.response().contains("successfully registered"));
        assertNull(result.currentUser());
    }

    @Test
    void testRegisterWithInvalidArgumentCount() {
        Command command = new Command("register", new String[] { "alice" });
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("Invalid count of arguments"));
    }

    @Test
    void testRegisterWithExistingUser() {
        Command command = new Command("register", new String[] { "bob", "pass" });
        doThrow(new UserAlreadyExistsException("User already exists"))
                .when(service).register("bob", "pass");

        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("Registration failed"));
    }

    @Test
    void testLogin() {
        Command command = new Command("login", new String[] { "alice", "password123" });
        when(service.login("alice", "password123")).thenReturn("Welcome back!");

        ClientCommandResult result = executor.execute(command, null);

        verify(service).login("alice", "password123");
        assertTrue(result.response().contains("Successful login"));
        assertEquals("alice", result.currentUser());
    }

    @Test
    void testLoginWithInvalidArgumentCount() {
        Command command = new Command("login", new String[] { "alice" });
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("Invalid count of arguments"));
    }

    @Test
    void testLoginWhenAlreadyLoggedIn() {
        Command command = new Command("login", new String[] { "bob", "password" });
        ClientCommandResult result = executor.execute(command, "alice");

        assertTrue(result.response().contains("already logged in"));
        assertEquals("alice", result.currentUser());
    }

    @Test
    void testLoginWithInvalidCredentials() {
        Command command = new Command("login", new String[] { "alice", "wrongpass" });
        doThrow(new UserNotFoundException("Invalid password"))
                .when(service).login("alice", "wrongpass");

        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("Login failed"));
        assertNull(result.currentUser());
    }

    @Test
    void testLogout() {
        Command command = new Command("logout", new String[] {});
        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).logout("alice");
        assertTrue(result.response().contains("successfully logged out"));
        assertNull(result.currentUser());
    }

    @Test
    void testLogoutNotLoggedIn() {
        Command command = new Command("logout", new String[] {});
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("not logged in"));
    }

    @Test
    void testLogoutWithExtraArguments() {
        Command command = new Command("logout", new String[] { "extra" });
        ClientCommandResult result = executor.execute(command, "alice");

        assertTrue(result.response().contains("Invalid count of arguments"));
    }

    @Test
    void testAddFriend() {
        Command command = new Command("add-friend", new String[] { "bob" });
        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).addFriend("alice", "bob");
        assertTrue(result.response().contains("successfully added"));
    }

    @Test
    void testAddFriendNotLoggedIn() {
        Command command = new Command("add-friend", new String[] { "bob" });
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("must be logged in"));
    }

    @Test
    void testAddFriendWithInvalidArgumentCount() {
        Command command = new Command("add-friend", new String[] {});
        ClientCommandResult result = executor.execute(command, "alice");

        assertTrue(result.response().contains("Invalid count of arguments"));
    }

    @Test
    void testRemoveFriend() {
        Command command = new Command("remove-friend", new String[] { "bob" });
        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).removeFriend("alice", "bob");
        assertTrue(result.response().contains("successfully removed"));
    }

    @Test
    void testRemoveFriendNotLoggedIn() {
        Command command = new Command("remove-friend", new String[] { "bob" });
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("must be logged in"));
    }

    @Test
    void testCreateGroup() {
        Command command = new Command("create-group", new String[] { "MyGroup", "bob", "charlie" });
        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).createGroup(eq("alice"), eq("MyGroup"), any(String[].class));
        assertTrue(result.response().contains("successfully created"));
    }

    @Test
    void testCreateGroupNotLoggedIn() {
        Command command = new Command("create-group", new String[] { "MyGroup", "bob", "charlie" });
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("must be logged in"));
    }

    @Test
    void testCreateGroupWithInsufficientArguments() {
        Command command = new Command("create-group", new String[] { "MyGroup", "bob" });
        ClientCommandResult result = executor.execute(command, "alice");

        assertTrue(result.response().contains("at least 3 arguments"));
    }

    @Test
    void testCreateGroupWhenAlreadyExists() {
        Command command = new Command("create-group", new String[] { "ExistingGroup", "bob", "charlie" });
        doThrow(new GroupAlreadyExistsException("Group exists"))
                .when(service).createGroup(eq("alice"), eq("ExistingGroup"), any(String[].class));

        ClientCommandResult result = executor.execute(command, "alice");

        assertTrue(result.response().contains("Failed to create group"));
    }

    @Test
    void testSplit() {
        Command command = new Command("split", new String[] { "100", "bob", "dinner" });
        when(service.split("alice", "bob", 100.0, "dinner")).thenReturn("Split successful");

        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).split("alice", "bob", 100.0, "dinner");
        assertTrue(result.response().contains("Split successful"));
    }

    @Test
    void testSplitNotLoggedIn() {
        Command command = new Command("split", new String[] { "100", "bob", "dinner" });
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("must be logged in"));
    }

    @Test
    void testSplitWithInsufficientArguments() {
        Command command = new Command("split", new String[] { "100", "bob" });
        ClientCommandResult result = executor.execute(command, "alice");

        assertTrue(result.response().contains("at least 3 arguments"));
    }

    @Test
    void testSplitWithInvalidAmount() {
        Command command = new Command("split", new String[] { "invalid", "bob", "dinner" });
        ClientCommandResult result = executor.execute(command, "alice");

        assertTrue(result.response().contains("Invalid amount format"));
    }

    @Test
    void testSplitWithMultiWordReason() {
        Command command = new Command("split", new String[] { "100", "bob", "dinner", "at", "restaurant" });
        when(service.split("alice", "bob", 100.0, "dinner at restaurant")).thenReturn("Split successful");

        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).split("alice", "bob", 100.0, "dinner at restaurant");
        assertTrue(result.response().contains("Split successful"));
    }

    @Test
    void testSplitGroup() {
        Command command = new Command("split-group", new String[] { "150", "MyGroup", "trip" });
        when(service.splitGroup("alice", "MyGroup", 150.0, "trip")).thenReturn("Split successful");

        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).splitGroup("alice", "MyGroup", 150.0, "trip");
        assertTrue(result.response().contains("Split successful"));
    }

    @Test
    void testSplitGroupNotLoggedIn() {
        Command command = new Command("split-group", new String[] { "150", "MyGroup", "trip" });
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("must be logged in"));
    }

    @Test
    void testSplitGroupWithInvalidAmount() {
        Command command = new Command("split-group", new String[] { "invalid", "MyGroup", "trip" });
        ClientCommandResult result = executor.execute(command, "alice");

        assertTrue(result.response().contains("Invalid amount format"));
    }

    @Test
    void testPayed() {
        Command command = new Command("payed", new String[] { "50", "bob" });
        when(service.payed("alice", "bob", 50.0)).thenReturn("Payment recorded");

        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).payed("alice", "bob", 50.0);
        assertTrue(result.response().contains("Payment recorded"));
    }

    @Test
    void testPayedNotLoggedIn() {
        Command command = new Command("payed", new String[] { "50", "bob" });
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("must be logged in"));
    }

    @Test
    void testPayedWithInvalidArgumentCount() {
        Command command = new Command("payed", new String[] { "50" });
        ClientCommandResult result = executor.execute(command, "alice");

        assertTrue(result.response().contains("Invalid count of arguments"));
    }

    @Test
    void testPayedWithInvalidAmount() {
        Command command = new Command("payed", new String[] { "invalid", "bob" });
        ClientCommandResult result = executor.execute(command, "alice");

        assertTrue(result.response().contains("Invalid amount format"));
    }

    @Test
    void testGetStatus() {
        Command command = new Command("get-status", new String[] {});
        when(service.getStatus("alice")).thenReturn("Status: No debts");

        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).getStatus("alice");
        assertTrue(result.response().contains("Status: No debts"));
    }

    @Test
    void testGetStatusNotLoggedIn() {
        Command command = new Command("get-status", new String[] {});
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("must be logged in"));
    }

    @Test
    void testGetStatusWithExtraArguments() {
        Command command = new Command("get-status", new String[] { "extra" });
        ClientCommandResult result = executor.execute(command, "alice");

        assertTrue(result.response().contains("Invalid count of arguments"));
    }

    @Test
    void testGetNotifications() {
        Command command = new Command("get-notifications", new String[] {});
        when(service.getNotifications("alice")).thenReturn("No notifications");

        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).getNotifications("alice");
        assertTrue(result.response().contains("No notifications"));
    }

    @Test
    void testGetNotificationsNotLoggedIn() {
        Command command = new Command("get-notifications", new String[] {});
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("must be logged in"));
    }

    @Test
    void testGetFriends() {
        Command command = new Command("get-friends", new String[] {});
        when(service.getFriends("alice")).thenReturn("Friends: bob, charlie");

        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).getFriends("alice");
        assertTrue(result.response().contains("Friends"));
    }

    @Test
    void testGetFriendsNotLoggedIn() {
        Command command = new Command("get-friends", new String[] {});
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("must be logged in"));
    }

    @Test
    void testGetGroups() {
        Command command = new Command("get-groups", new String[] {});
        when(service.getGroups("alice")).thenReturn("Groups: MyGroup");

        ClientCommandResult result = executor.execute(command, "alice");

        verify(service).getGroups("alice");
        assertTrue(result.response().contains("Groups"));
    }

    @Test
    void testGetGroupsNotLoggedIn() {
        Command command = new Command("get-groups", new String[] {});
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("must be logged in"));
    }

    @Test
    void testHelp() {
        Command command = new Command("help", new String[] {});
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("Available commands"));
        assertTrue(result.response().contains("register"));
        assertTrue(result.response().contains("login"));
    }

    @Test
    void testUnknownCommand() {
        Command command = new Command("unknown", new String[] {});
        ClientCommandResult result = executor.execute(command, null);

        assertTrue(result.response().contains("Unknown command"));
    }

    @Test
    void testHandleClientDisconnect() {
        executor.handleClientDisconnect("alice");

        verify(service).logout("alice");
    }

    @Test
    void testHandleClientDisconnectNotLoggedIn() {
        executor.handleClientDisconnect(null);

        verify(service, never()).logout(anyString());
    }

    @Test
    void testHandleClientDisconnectWithException() {
        doThrow(new RuntimeException("Error")).when(service).logout("bob");

        assertDoesNotThrow(() -> executor.handleClientDisconnect("bob"));
    }
}





