package bg.sofia.uni.fmi.mjt.splitwise.user;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {
    @Test
    void testUserCreation() {
        byte[] hash = "hash".getBytes();
        byte[] salt = "salt".getBytes();

        User user = new User("Alice", hash, salt);
        assertEquals("Alice", user.name());
        assertArrayEquals(hash, user.passwordHash());
        assertArrayEquals(salt, user.salt());

        assertThrows(IllegalArgumentException.class, () -> new User(null, hash, salt));
        assertThrows(IllegalArgumentException.class, () -> new User("", hash, salt));
        assertThrows(IllegalArgumentException.class, () -> new User("   ", hash, salt));
        assertThrows(IllegalArgumentException.class, () -> new User("Alice", null, salt));
        assertThrows(IllegalArgumentException.class, () -> new User("Alice", new byte[0], salt));
        assertThrows(IllegalArgumentException.class, () -> new User("Alice", hash, null));
        assertThrows(IllegalArgumentException.class, () -> new User("Alice", hash, new byte[0]));
    }

    @Test
    void testEquals() {
        User user1 = new User("Alice", "hash1".getBytes(), "salt1".getBytes());
        User user2 = new User("Alice", "hash2".getBytes(), "salt2".getBytes());
        User user3 = new User("Bob", "hash1".getBytes(), "salt1".getBytes());

        assertEquals(user1, user2);
        assertNotEquals(user1, user3);
    }

    @Test
    void testHashCode() {
        User user1 = new User("Alice", "hash1".getBytes(), "salt1".getBytes());
        User user2 = new User("Alice", "hash2".getBytes(), "salt2".getBytes());

        assertEquals(user1.hashCode(), user2.hashCode());
    }

    @Test
    void testOf() {
        User user = new User("TestUser", "hash".getBytes(), "salt".getBytes());

        String line = "Alice|hashValue|saltValue";
        User parsed = user.of(line);

        assertEquals("Alice", parsed.name());
        assertNotNull(parsed.passwordHash());
        assertNotNull(parsed.salt());

        assertThrows(IllegalArgumentException.class, () -> user.of("Alice|hash"));
        assertThrows(IllegalArgumentException.class, () -> user.of("Alice"));
        assertThrows(IllegalArgumentException.class, () -> user.of("Alice|hash|salt|extra"));
    }
}


