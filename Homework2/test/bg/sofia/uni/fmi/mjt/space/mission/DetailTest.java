package bg.sofia.uni.fmi.mjt.space.mission;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DetailTest {
    @Test
    void testConstructor() {
        assertThrows(IllegalArgumentException.class, () -> new Detail(null, "description"));
        assertThrows(IllegalArgumentException.class, () -> new Detail("", "description"));
        assertThrows(IllegalArgumentException.class, () -> new Detail("   ", "description"));
        assertThrows(IllegalArgumentException.class, () -> new Detail("Rocket", null));
        assertThrows(IllegalArgumentException.class, () -> new Detail("Rocket", ""));
        assertThrows(IllegalArgumentException.class, () -> new Detail("Rocket", "   "));
    }

    @Test
    void testOfThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> Detail.of(null));
        assertThrows(IllegalArgumentException.class, () -> Detail.of(""));
        assertThrows(IllegalArgumentException.class, () -> Detail.of("   "));
    }

    @Test
    void testOfWithInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () -> Detail.of("RocketOnly"));
    }

    @Test
    void testOfWithValidInput() {
        Detail detail = Detail.of("Falcon 9 | Starlink Satellite");
        assert (detail.rocketName().equals("Falcon 9"));
        assert (detail.payload().equals("Starlink Satellite"));
    }
}