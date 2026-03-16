package bg.sofia.uni.fmi.mjt.splitwise.service;

import bg.sofia.uni.fmi.mjt.splitwise.exception.GroupAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.splitwise.exception.NoSuchGroupException;
import bg.sofia.uni.fmi.mjt.splitwise.exception.UserAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.splitwise.exception.UserNotFoundException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SplitWiseServiceTest {

    private SplitWiseService service;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        service = new SplitWiseService(tempDir.toString());
    }

    @AfterEach
    void tearDown() {
        service.saveData();
    }

    @Test
    void testRegister() {
        service.register("alice", "password123");
        assertThrows(UserAlreadyExistsException.class, () -> service.register("alice", "password456"));

        assertThrows(IllegalArgumentException.class, () -> service.register(null, "password"));
        assertThrows(IllegalArgumentException.class, () -> service.register("", "password"));
        assertThrows(IllegalArgumentException.class, () -> service.register("   ", "password"));
        assertThrows(IllegalArgumentException.class, () -> service.register("alice", null));
        assertThrows(IllegalArgumentException.class, () -> service.register("alice", ""));
    }

    @Test
    void testLogin() {
        service.register("alice", "password123");

        String notification = service.login("alice", "password123");
        assertNotNull(notification);

        assertThrows(IllegalStateException.class, () -> service.login("alice", "password123"));
        service.logout("alice");

        assertThrows(UserNotFoundException.class, () -> service.login("bob", "password"));
        assertThrows(UserNotFoundException.class, () -> service.login("alice", "wrongpassword"));
    }

    @Test
    void testLogout() {
        service.register("alice", "password123");
        service.login("alice", "password123");

        service.logout("alice");

        assertThrows(IllegalArgumentException.class, () -> service.addFriend("alice", "bob"));
    }

    @Test
    void testAddFriend() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");

        service.addFriend("alice", "bob");

        String friends = service.getFriends("alice");
        assertTrue(friends.contains("bob"));

        assertThrows(IllegalArgumentException.class, () -> service.addFriend("alice", "bob"));
        assertThrows(UserNotFoundException.class, () -> service.addFriend("alice", "nonexistent"));
        assertThrows(IllegalArgumentException.class, () -> service.addFriend("alice", "alice"));
    }

    @Test
    void testRemoveFriend() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");
        service.addFriend("alice", "bob");

        service.removeFriend("alice", "bob");

        String friends = service.getFriends("alice");
        assertFalse(friends.contains("bob"));
    }

    @Test
    void testCreateGroup() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.register("charlie", "password789");
        service.login("alice", "password123");

        service.createGroup("alice", "TestGroup", new String[] { "bob", "charlie" });

        String groups = service.getGroups("alice");
        assertTrue(groups.contains("TestGroup"));

        assertThrows(GroupAlreadyExistsException.class,
                () -> service.createGroup("alice", "TestGroup", new String[] { "bob", "charlie" }));
        assertThrows(IllegalArgumentException.class,
                () -> service.createGroup("alice", null, new String[] { "bob" }));
        assertThrows(IllegalArgumentException.class,
                () -> service.createGroup("alice", "SmallGroup", new String[] { "bob" }));
        assertThrows(UserNotFoundException.class,
                () -> service.createGroup("alice", "NewGroup", new String[] { "bob", "nonexistent" }));
    }

    @Test
    void testSplit() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");
        service.addFriend("alice", "bob");

        String result = service.split("alice", "bob", 100.0, "dinner");

        assertTrue(result.contains("50.00"));

        assertThrows(IllegalArgumentException.class,
                () -> service.split("alice", "bob", 0.0, "test"));
        assertThrows(IllegalArgumentException.class,
                () -> service.split("alice", "bob", -50.0, "test"));
    }

    @Test
    void testSplitGroup() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.register("charlie", "password789");
        service.login("alice", "password123");
        service.createGroup("alice", "TestGroup", new String[] { "bob", "charlie" });

        String result = service.splitGroup("alice", "TestGroup", 150.0, "dinner");

        assertTrue(result.contains("150.00"));
        assertTrue(result.contains("TestGroup"));

        assertThrows(NoSuchGroupException.class,
                () -> service.splitGroup("alice", "NonExistent", 100.0, "dinner"));
        assertThrows(IllegalArgumentException.class,
                () -> service.splitGroup("alice", "TestGroup", 0.0, "dinner"));
    }

    @Test
    void testPayed() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");
        service.addFriend("alice", "bob");
        service.split("alice", "bob", 100.0, "dinner");

        String result = service.payed("alice", "bob", 50.0);

        assertTrue(result.contains("50.00"));
        assertTrue(result.contains("bob"));

        assertThrows(IllegalArgumentException.class,
                () -> service.payed("alice", "bob", 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> service.payed("alice", "bob", -50.0));
        assertThrows(IllegalArgumentException.class,
                () -> service.payed("alice", "bob", 200.0));
    }

    @Test
    void testGetStatus() {
        service.register("alice", "password123");
        service.login("alice", "password123");

        String status = service.getStatus("alice");
        assertTrue(status.contains("No pending debts"));

        service.register("bob", "password456");
        service.addFriend("alice", "bob");
        service.split("alice", "bob", 100.0, "dinner");

        status = service.getStatus("alice");
        assertTrue(status.contains("bob"));
        assertTrue(status.contains("50.00"));
    }

    @Test
    void testGetFriends() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");

        String friends = service.getFriends("alice");
        assertTrue(friends.contains("no friends"));

        service.addFriend("alice", "bob");
        friends = service.getFriends("alice");
        assertTrue(friends.contains("bob"));
    }

    @Test
    void testGetGroups() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.register("charlie", "password789");
        service.login("alice", "password123");

        String groups = service.getGroups("alice");
        assertTrue(groups.contains("not a member"));

        service.createGroup("alice", "TestGroup", new String[] { "bob", "charlie" });
        groups = service.getGroups("alice");
        assertTrue(groups.contains("TestGroup"));
    }

    @Test
    void testGetNotifications() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");
        service.addFriend("alice", "bob");
        service.split("alice", "bob", 100.0, "dinner");
        service.logout("alice");

        String notifications = service.login("bob", "password456");
        assertTrue(notifications.contains("alice") || notifications.contains("Notifications"));
    }

    @Test
    void testSplitWithNonFriend() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");

        assertThrows(IllegalArgumentException.class,
                () -> service.split("alice", "bob", 100.0, "dinner"));
    }

    @Test
    void testSplitWithNonExistentUser() {
        service.register("alice", "password123");
        service.login("alice", "password123");

        assertThrows(IllegalArgumentException.class,
                () -> service.split("alice", "nonexistent", 100.0, "dinner"));
    }

    @Test
    void testSplitGroupWhenNotMember() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.register("charlie", "password789");
        service.register("david", "password000");
        service.login("alice", "password123");
        service.createGroup("alice", "TestGroup", new String[] { "bob", "charlie" });
        service.logout("alice");

        service.login("david", "password000");

        assertThrows(IllegalArgumentException.class,
                () -> service.splitGroup("david", "TestGroup", 100.0, "dinner"));
    }

    @Test
    void testPayedWhenNoDebt() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");
        service.addFriend("alice", "bob");

        assertThrows(IllegalArgumentException.class,
                () -> service.payed("alice", "bob", 50.0));
    }

    @Test
    void testPayedWithNonExistentUser() {
        service.register("alice", "password123");
        service.login("alice", "password123");

        assertThrows(IllegalArgumentException.class,
                () -> service.payed("alice", "nonexistent", 50.0));
    }

    @Test
    void testPayedWithNonFriend() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");

        assertThrows(IllegalArgumentException.class,
                () -> service.payed("alice", "bob", 50.0));
    }

    @Test
    void testRemoveFriendWhenNotFriends() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");

        assertThrows(IllegalArgumentException.class,
                () -> service.removeFriend("alice", "bob"));
    }

    @Test
    void testRemoveFriendWithNonExistentUser() {
        service.register("alice", "password123");
        service.login("alice", "password123");

        assertThrows(UserNotFoundException.class,
                () -> service.removeFriend("alice", "nonexistent"));
    }

    @Test
    void testGetStatusWithGroupDebts() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.register("charlie", "password789");
        service.login("alice", "password123");
        service.createGroup("alice", "TestGroup", new String[] { "bob", "charlie" });
        service.splitGroup("alice", "TestGroup", 150.0, "trip");

        String status = service.getStatus("alice");
        assertTrue(status.contains("TestGroup"));
        assertTrue(status.contains("bob"));
        assertTrue(status.contains("charlie"));
    }

    @Test
    void testGetStatusWhenUserOwes() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");
        service.addFriend("alice", "bob");
        service.logout("alice");

        service.login("bob", "password456");
        service.split("bob", "alice", 100.0, "dinner");
        service.logout("bob");

        service.login("alice", "password123");
        String status = service.getStatus("alice");
        assertTrue(status.contains("You owe"));
        assertTrue(status.contains("bob"));
    }

    @Test
    void testPayedCompleteDebt() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");
        service.addFriend("alice", "bob");
        service.split("alice", "bob", 100.0, "dinner");

        String result = service.payed("alice", "bob", 50.0);
        assertTrue(result.contains("No debt"));
    }

    @Test
    void testGetNotificationsWhenEmpty() {
        service.register("alice", "password123");
        service.login("alice", "password123");

        String notifications = service.getNotifications("alice");
        assertTrue(notifications.contains("No notifications"));
    }

    @Test
    void testGetStatusWithFriendOwingMoney() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");
        service.addFriend("alice", "bob");
        service.split("alice", "bob", 100.0, "dinner");

        String status = service.getStatus("alice");
        assertTrue(status.contains("Owes you"));
        assertTrue(status.contains("bob"));
        assertTrue(status.contains("50.00"));
    }

    @Test
    void testPayedNotification() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.login("alice", "password123");
        service.addFriend("alice", "bob");
        service.split("alice", "bob", 100.0, "dinner");
        service.payed("alice", "bob", 30.0);
        service.logout("alice");

        String notifications = service.login("bob", "password456");
        assertTrue(notifications.contains("approved") || notifications.contains("payment"));
    }

    @Test
    void testGetStatusWithNoDebtsInGroup() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.register("charlie", "password789");
        service.login("alice", "password123");
        service.createGroup("alice", "TestGroup", new String[] { "bob", "charlie" });

        String status = service.getStatus("alice");
        assertTrue(status.contains("No pending debts"));
    }

    @Test
    void testGetStatusWithMultipleFriendsAndGroups() {
        service.register("alice", "password123");
        service.register("bob", "password456");
        service.register("charlie", "password789");
        service.register("david", "password000");

        service.login("alice", "password123");
        service.addFriend("alice", "bob");
        service.addFriend("alice", "charlie");
        service.createGroup("alice", "Group1", new String[] { "bob", "charlie" });
        service.createGroup("alice", "Group2", new String[] { "david", "bob" });

        service.split("alice", "bob", 100.0, "dinner");
        service.splitGroup("alice", "Group1", 300.0, "trip");

        String status = service.getStatus("alice");
        assertTrue(status.contains("Friends:"));
        assertTrue(status.contains("Groups:"));
        assertTrue(status.contains("bob"));
        assertTrue(status.contains("Group1"));
    }
}
