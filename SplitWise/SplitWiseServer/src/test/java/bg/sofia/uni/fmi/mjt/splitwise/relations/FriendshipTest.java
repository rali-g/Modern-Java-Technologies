package bg.sofia.uni.fmi.mjt.splitwise.relations;

import bg.sofia.uni.fmi.mjt.splitwise.exception.InvalidRelationSizeException;
import bg.sofia.uni.fmi.mjt.splitwise.exception.InvalidRelationStateException;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FriendshipTest {

    private User alice;
    private User bob;
    private User charlie;
    private Friendship friendship;

    @BeforeEach
    void setUp() {
        alice = new User("Alice", "hash1".getBytes(), "salt1".getBytes());
        bob = new User("Bob", "hash2".getBytes(), "salt2".getBytes());
        charlie = new User("Charlie", "hash3".getBytes(), "salt3".getBytes());
        friendship = new Friendship(Set.of(alice, bob));
    }

    @Test
    void testFriendshipCreation() {
        assertThrows(IllegalArgumentException.class, () -> new Friendship(null));
        assertThrows(IllegalArgumentException.class, () -> new Friendship(Set.of()));
        assertThrows(InvalidRelationSizeException.class, () -> new Friendship(Set.of(alice)));
        assertThrows(InvalidRelationSizeException.class, () -> new Friendship(Set.of(alice, bob, charlie)));

        Friendship valid = new Friendship(Set.of(alice, bob));
        assertEquals(2, valid.getUsers().size());
        assertTrue(valid.getUsers().containsAll(Set.of(alice, bob)));
    }

    @Test
    void testAddDebt() {
        assertEquals(0.0, friendship.getDebt(alice, bob));

        friendship.addDebt(alice, bob, 100.0);
        assertEquals(100.0, friendship.getDebt(alice, bob));

        assertThrows(IllegalArgumentException.class, () -> friendship.addDebt(null, bob, 100.0));
        assertThrows(IllegalArgumentException.class, () -> friendship.addDebt(alice, null, 100.0));
        assertThrows(IllegalArgumentException.class, () -> friendship.addDebt(alice, bob, 0.0));
        assertThrows(IllegalArgumentException.class, () -> friendship.addDebt(alice, bob, -50.0));
        assertThrows(InvalidRelationStateException.class, () -> friendship.addDebt(alice, alice, 100.0));
        assertThrows(InvalidRelationStateException.class, () -> friendship.addDebt(alice, charlie, 100.0));
    }

    @Test
    void testGetDebt() {
        friendship.addDebt(alice, bob, 100.0);
        assertEquals(100.0, friendship.getDebt(alice, bob));

        assertThrows(IllegalArgumentException.class, () -> friendship.getDebt(null, bob));
        assertThrows(IllegalArgumentException.class, () -> friendship.getDebt(alice, null));
        assertThrows(InvalidRelationStateException.class, () -> friendship.getDebt(alice, alice));
        assertThrows(InvalidRelationStateException.class, () -> friendship.getDebt(alice, charlie));
    }

    @Test
    void testEquals() {
        Friendship friendship1 = new Friendship(Set.of(alice, bob));
        Friendship friendship2 = new Friendship(Set.of(bob, alice));
        Friendship friendship3 = new Friendship(Set.of(alice, charlie));

        assertEquals(friendship1, friendship2);
        assertNotEquals(friendship1, friendship3);
    }

    @Test
    void testHashCode() {
        Friendship friendship1 = new Friendship(Set.of(alice, bob));
        Friendship friendship2 = new Friendship(Set.of(bob, alice));

        assertEquals(friendship1.hashCode(), friendship2.hashCode());
    }
}


