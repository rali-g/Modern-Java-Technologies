package bg.sofia.uni.fmi.mjt.splitwise.relations.debts;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PairTest {

    @Test
    void testPairCreation() {
        Pair<Integer, String> pair = new Pair<>(42, "answer");

        assertEquals(42, pair.first());
        assertEquals("answer", pair.second());

        assertThrows(IllegalArgumentException.class, () -> new Pair<>(null, "second"));
        assertThrows(IllegalArgumentException.class, () -> new Pair<>("first", null));
    }

    @Test
    void testEquals() {
        Pair<String, String> pair1 = new Pair<>("a", "b");
        Pair<String, String> pair2 = new Pair<>("a", "b");
        Pair<String, String> pair3 = new Pair<>("b", "a");

        assertEquals(pair1, pair2);
        assertNotEquals(pair1, pair3);
    }

    @Test
    void testHashCode() {
        Pair<String, String> pair1 = new Pair<>("a", "b");
        Pair<String, String> pair2 = new Pair<>("a", "b");

        assertEquals(pair1.hashCode(), pair2.hashCode());
    }
}


