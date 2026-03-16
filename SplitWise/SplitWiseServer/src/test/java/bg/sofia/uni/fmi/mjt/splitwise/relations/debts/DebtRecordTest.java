package bg.sofia.uni.fmi.mjt.splitwise.relations.debts;

import bg.sofia.uni.fmi.mjt.splitwise.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DebtRecordTest {

    private DebtRecord debtRecord;
    private User alice;
    private User bob;
    private User charlie;

    @BeforeEach
    void setUp() {
        debtRecord = new DebtRecord();
        alice = new User("Alice", "hash1".getBytes(), "salt1".getBytes());
        bob = new User("Bob", "hash2".getBytes(), "salt2".getBytes());
        charlie = new User("Charlie", "hash3".getBytes(), "salt3".getBytes());
    }

    @Test
    void testAddDebt() {
        assertEquals(0.0, debtRecord.getDebt(alice, bob));

        debtRecord.addDebt(alice, bob, 100.0);
        assertEquals(100.0, debtRecord.getDebt(alice, bob));
        assertEquals(-100.0, debtRecord.getDebt(bob, alice));

        debtRecord.addDebt(alice, bob, 50.0);
        assertEquals(150.0, debtRecord.getDebt(alice, bob));

        assertThrows(IllegalArgumentException.class, () -> debtRecord.addDebt(null, bob, 100.0));
        assertThrows(IllegalArgumentException.class, () -> debtRecord.addDebt(alice, null, 100.0));
        assertThrows(IllegalArgumentException.class, () -> debtRecord.addDebt(alice, bob, 0.0));
        assertThrows(IllegalArgumentException.class, () -> debtRecord.addDebt(alice, bob, -50.0));
    }

    @Test
    void testGetDebt() {
        debtRecord.addDebt(alice, bob, 100.0);
        debtRecord.addDebt(bob, charlie, 50.0);
        debtRecord.addDebt(charlie, alice, 30.0);

        assertEquals(100.0, debtRecord.getDebt(alice, bob));
        assertEquals(50.0, debtRecord.getDebt(bob, charlie));
        assertEquals(30.0, debtRecord.getDebt(charlie, alice));
        assertEquals(-30.0, debtRecord.getDebt(alice, charlie));

        assertThrows(IllegalArgumentException.class, () -> debtRecord.getDebt(null, bob));
        assertThrows(IllegalArgumentException.class, () -> debtRecord.getDebt(alice, null));
    }

    @Test
    void testDebtReduction() {
        debtRecord.addDebt(alice, bob, 100.0);
        debtRecord.addDebt(bob, alice, 40.0);
        assertEquals(60.0, debtRecord.getDebt(alice, bob));

        debtRecord.addDebt(bob, alice, 100.0);
        assertEquals(-40.0, debtRecord.getDebt(alice, bob));
        assertEquals(40.0, debtRecord.getDebt(bob, alice));
    }

    @Test
    void testDebtClearing() {
        debtRecord.addDebt(alice, bob, 100.0);
        debtRecord.addDebt(bob, alice, 100.0);
        assertEquals(0.0, debtRecord.getDebt(alice, bob));

        debtRecord.addDebt(alice, bob, 0.000001);
        assertEquals(0.0, debtRecord.getDebt(alice, bob));
    }
}



