package bg.sofia.uni.fmi.mjt.splitwise.relations.manager;

import bg.sofia.uni.fmi.mjt.splitwise.exception.GroupAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.splitwise.exception.NoSuchGroupException;
import bg.sofia.uni.fmi.mjt.splitwise.relations.Group;
import bg.sofia.uni.fmi.mjt.splitwise.relations.debts.DebtRecord;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GroupManagerTest {

    private GroupManager groupManager;
    private User alice;
    private User bob;
    private User charlie;
    private User david;

    @BeforeEach
    void setUp() {
        groupManager = new GroupManager();
        alice = new User("Alice", "hash1".getBytes(), "salt1".getBytes());
        bob = new User("Bob", "hash2".getBytes(), "salt2".getBytes());
        charlie = new User("Charlie", "hash3".getBytes(), "salt3".getBytes());
        david = new User("David", "hash4".getBytes(), "salt4".getBytes());
    }

    @Test
    void testAddGroup() {
        Group group1 = new Group(Set.of(alice, bob, charlie), new DebtRecord(), "Group1");
        Group group2 = new Group(Set.of(alice, bob, david), new DebtRecord(), "Group2");

        groupManager.addGroup(group1);
        groupManager.addGroup(group2);

        assertEquals(group1, groupManager.getGroup("Group1"));
        assertEquals(group2, groupManager.getGroup("Group2"));

        assertThrows(IllegalArgumentException.class, () -> groupManager.addGroup(null));
        assertThrows(GroupAlreadyExistsException.class, () -> groupManager.addGroup(group1));
    }

    @Test
    void testRemoveGroup() {
        Group group = new Group(Set.of(alice, bob, charlie), new DebtRecord(), "TestGroup");
        groupManager.addGroup(group);

        groupManager.removeGroup("TestGroup");
        assertThrows(NoSuchGroupException.class, () -> groupManager.getGroup("TestGroup"));

        assertThrows(IllegalArgumentException.class, () -> groupManager.removeGroup(null));
        assertThrows(NoSuchGroupException.class, () -> groupManager.removeGroup("NonExisting"));
    }

    @Test
    void testGetGroup() {
        Group group = new Group(Set.of(alice, bob, charlie), new DebtRecord(), "TestGroup");
        groupManager.addGroup(group);

        assertEquals(group, groupManager.getGroup("TestGroup"));

        assertThrows(IllegalArgumentException.class, () -> groupManager.getGroup(null));
        assertThrows(NoSuchGroupException.class, () -> groupManager.getGroup("NonExisting"));
    }

    @Test
    void testGetGroupsByUsername() {
        Group group1 = new Group(Set.of(alice, bob, charlie), new DebtRecord(), "Group1");
        Group group2 = new Group(Set.of(alice, bob, david), new DebtRecord(), "Group2");
        Group group3 = new Group(Set.of(bob, charlie, david), new DebtRecord(), "Group3");

        groupManager.addGroup(group1);
        groupManager.addGroup(group2);
        groupManager.addGroup(group3);

        Set<Group> aliceGroups = groupManager.getGroupsByUsername("Alice");
        assertEquals(2, aliceGroups.size());
        assertTrue(aliceGroups.containsAll(Set.of(group1, group2)));

        Set<Group> bobGroups = groupManager.getGroupsByUsername("Bob");
        assertEquals(3, bobGroups.size());

        Set<Group> emmaGroups = groupManager.getGroupsByUsername("Emma");
        assertEquals(0, emmaGroups.size());

        assertThrows(IllegalArgumentException.class, () -> groupManager.getGroupsByUsername(null));
    }

    @Test
    void testMultipleGroups() {
        Group group1 = new Group(Set.of(alice, bob, charlie), new DebtRecord(), "Group1");
        Group group2 = new Group(Set.of(alice, bob, david), new DebtRecord(), "Group2");

        groupManager.addGroup(group1);
        groupManager.addGroup(group2);

        groupManager.removeGroup("Group1");

        assertDoesNotThrow(() -> groupManager.getGroup("Group2"));
        assertEquals(1, groupManager.getGroupsByUsername("Alice").size());
    }

    @Test
    void testCaseSensitiveNames() {
        Group group1 = new Group(Set.of(alice, bob, charlie), new DebtRecord(), "TestGroup");
        Group group2 = new Group(Set.of(alice, bob, david), new DebtRecord(), "testgroup");

        groupManager.addGroup(group1);
        assertDoesNotThrow(() -> groupManager.addGroup(group2));

        assertEquals(group1, groupManager.getGroup("TestGroup"));
        assertEquals(group2, groupManager.getGroup("testgroup"));
    }
}


