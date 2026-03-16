package bg.sofia.uni.fmi.mjt.splitwise.relations;

import bg.sofia.uni.fmi.mjt.splitwise.exception.InvalidRelationSizeException;
import bg.sofia.uni.fmi.mjt.splitwise.exception.InvalidRelationStateException;
import bg.sofia.uni.fmi.mjt.splitwise.relations.debts.DebtRecord;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GroupTest {

    private User alice;
    private User bob;
    private User charlie;
    private User david;
    private DebtRecord debtRecord;
    private Group group;

    @BeforeEach
    void setUp() {
        alice = new User("Alice", "hash1".getBytes(), "salt1".getBytes());
        bob = new User("Bob", "hash2".getBytes(), "salt2".getBytes());
        charlie = new User("Charlie", "hash3".getBytes(), "salt3".getBytes());
        david = new User("David", "hash4".getBytes(), "salt4".getBytes());
        debtRecord = new DebtRecord();
        group = new Group(Set.of(alice, bob, charlie), debtRecord, "Test Group");
    }

    @Test
    void testGroupCreation() {
        assertThrows(IllegalArgumentException.class, () -> new Group(null, debtRecord, "Test"));
        assertThrows(IllegalArgumentException.class, () -> new Group(Set.of(), debtRecord, "Test"));
        assertThrows(IllegalArgumentException.class, () -> new Group(Set.of(alice, bob, charlie), null, "Test"));
        assertThrows(IllegalArgumentException.class, () -> new Group(Set.of(alice, bob, charlie), debtRecord, null));
        assertThrows(IllegalArgumentException.class, () -> new Group(Set.of(alice, bob, charlie), debtRecord, "   "));
        assertThrows(InvalidRelationSizeException.class, () -> new Group(Set.of(alice, bob), debtRecord, "Test"));

        Group valid = new Group(Set.of(alice, bob, charlie, david), debtRecord, "Valid Group");
        assertEquals("Valid Group", valid.getName());
        assertEquals(4, valid.getUsers().size());
    }

    @Test
    void testAddUser() {
        Set<User> users = new HashSet<>(Set.of(alice, bob, charlie));
        Group mutableGroup = new Group(users, debtRecord, "Test");

        mutableGroup.addUser(david);
        assertEquals(4, mutableGroup.getUsers().size());
        assertTrue(mutableGroup.getUsers().contains(david));

        assertThrows(IllegalArgumentException.class, () -> group.addUser(null));
        assertThrows(IllegalArgumentException.class, () -> group.addUser(alice));
    }

    @Test
    void testRemoveUser() {
        Set<User> users = new HashSet<>(Set.of(alice, bob, charlie));
        Group mutableGroup = new Group(users, debtRecord, "Test");

        mutableGroup.addUser(david);
        mutableGroup.removeUser(david);
        assertEquals(3, mutableGroup.getUsers().size());
        assertFalse(mutableGroup.getUsers().contains(david));

        assertThrows(IllegalArgumentException.class, () -> group.removeUser(null));
        assertThrows(IllegalArgumentException.class, () -> group.removeUser(david));
        assertThrows(InvalidRelationSizeException.class, () -> group.removeUser(alice));
    }

    @Test
    void testAddDebt() {
        assertEquals(0.0, group.getDebt(alice, bob));

        group.addDebt(alice, bob, 100.0);
        assertEquals(100.0, group.getDebt(alice, bob));

        assertThrows(IllegalArgumentException.class, () -> group.addDebt(null, bob, 100.0));
        assertThrows(IllegalArgumentException.class, () -> group.addDebt(alice, null, 100.0));
        assertThrows(IllegalArgumentException.class, () -> group.addDebt(alice, bob, 0.0));
        assertThrows(IllegalArgumentException.class, () -> group.addDebt(alice, bob, -50.0));
        assertThrows(InvalidRelationStateException.class, () -> group.addDebt(alice, alice, 100.0));
        assertThrows(InvalidRelationStateException.class, () -> group.addDebt(alice, david, 100.0));
    }

    @Test
    void testGetDebt() {
        group.addDebt(alice, bob, 100.0);
        assertEquals(100.0, group.getDebt(alice, bob));

        assertThrows(IllegalArgumentException.class, () -> group.getDebt(null, bob));
        assertThrows(IllegalArgumentException.class, () -> group.getDebt(alice, null));
        assertThrows(InvalidRelationStateException.class, () -> group.getDebt(alice, alice));
        assertThrows(InvalidRelationStateException.class, () -> group.getDebt(alice, david));
    }

    @Test
    void testEquals() {
        Group group1 = new Group(Set.of(alice, bob, charlie), debtRecord, "Test Group");
        Group group2 = new Group(Set.of(alice, bob, charlie), new DebtRecord(), "Test Group");
        Group group3 = new Group(Set.of(alice, bob, charlie), debtRecord, "Other Group");
        Group group4 = new Group(Set.of(alice, bob, david), debtRecord, "Test Group");

        assertEquals(group1, group2);
        assertNotEquals(group1, group3);
        assertNotEquals(group1, group4);
    }

    @Test
    void testHashCode() {
        Group group1 = new Group(Set.of(alice, bob, charlie), debtRecord, "Test Group");
        Group group2 = new Group(Set.of(alice, bob, charlie), new DebtRecord(), "Test Group");

        assertEquals(group1.hashCode(), group2.hashCode());
    }
}


