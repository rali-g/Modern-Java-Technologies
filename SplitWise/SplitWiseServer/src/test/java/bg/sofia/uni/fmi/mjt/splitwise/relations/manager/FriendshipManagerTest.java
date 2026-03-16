package bg.sofia.uni.fmi.mjt.splitwise.relations.manager;

import bg.sofia.uni.fmi.mjt.splitwise.relations.Friendship;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FriendshipManagerTest {

    private FriendshipManager friendshipManager;
    private User alice;
    private User bob;
    private User charlie;

    @BeforeEach
    void setUp() {
        friendshipManager = new FriendshipManager();
        alice = new User("Alice", "hash1".getBytes(), "salt1".getBytes());
        bob = new User("Bob", "hash2".getBytes(), "salt2".getBytes());
        charlie = new User("Charlie", "hash3".getBytes(), "salt3".getBytes());
    }

    @Test
    void testAddFriendship() {
        friendshipManager.addFriendship(alice, bob);
        assertTrue(friendshipManager.areFriends(alice, bob));
        assertTrue(friendshipManager.areFriends(bob, alice));

        friendshipManager.addFriendship(alice, bob);
        assertTrue(friendshipManager.areFriends(alice, bob));

        assertThrows(IllegalArgumentException.class, () -> friendshipManager.addFriendship(null, bob));
        assertThrows(IllegalArgumentException.class, () -> friendshipManager.addFriendship(alice, null));
        assertThrows(IllegalArgumentException.class, () -> friendshipManager.addFriendship(alice, alice));
    }

    @Test
    void testRemoveFriendship() {
        friendshipManager.addFriendship(alice, bob);
        friendshipManager.removeFriendship(alice, bob);
        assertFalse(friendshipManager.areFriends(alice, bob));

        assertDoesNotThrow(() -> friendshipManager.removeFriendship(alice, charlie));
    }

    @Test
    void testAreFriends() {
        assertFalse(friendshipManager.areFriends(alice, bob));

        friendshipManager.addFriendship(alice, bob);
        assertTrue(friendshipManager.areFriends(alice, bob));
    }

    @Test
    void testGetFriends() {
        assertEquals(0, friendshipManager.getFriends(alice).size());

        friendshipManager.addFriendship(alice, bob);
        friendshipManager.addFriendship(alice, charlie);

        Set<User> friends = friendshipManager.getFriends(alice);
        assertEquals(2, friends.size());
        assertTrue(friends.containsAll(Set.of(bob, charlie)));

        assertThrows(UnsupportedOperationException.class,
                () -> friends.add(new User("Test", "h".getBytes(), "s".getBytes())));
    }

    @Test
    void testGetFriendship() {
        assertNull(friendshipManager.getFriendship(alice, bob));

        friendshipManager.addFriendship(alice, bob);
        Friendship friendship = friendshipManager.getFriendship(alice, bob);

        assertNotNull(friendship);
        assertEquals(friendship, friendshipManager.getFriendship(bob, alice));
    }

    @Test
    void testMultipleFriendships() {
        friendshipManager.addFriendship(alice, bob);
        friendshipManager.addFriendship(bob, charlie);

        assertTrue(friendshipManager.areFriends(alice, bob));
        assertTrue(friendshipManager.areFriends(bob, charlie));
        assertFalse(friendshipManager.areFriends(alice, charlie));

        assertEquals(1, friendshipManager.getFriends(alice).size());
        assertEquals(2, friendshipManager.getFriends(bob).size());
    }
}


