package bg.sofia.uni.fmi.mjt.space.rocket;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RocketTest {
    @Test
    void testConstructor() {
        assertThrows(IllegalArgumentException.class, () -> new Rocket(null, "", null, null));
        assertThrows(IllegalArgumentException.class, () -> new Rocket("", null, null, null));
    }

    @Test
    void testOfThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> Rocket.of(null));
        assertThrows(IllegalArgumentException.class, () -> Rocket.of(""));
        assertThrows(IllegalArgumentException.class, () -> Rocket.of("   "));
    }

    @Test
    void testOfWithInvalidFormat() {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> Rocket.of("RocketOnly"));
    }

    @Test
    void testOfWithEmptyWiki() {
        Rocket rocket = Rocket.of("109,Ceres-1,,19.0 m");
        assert (rocket.id().equals("109"));
        assert (rocket.name().equals("Ceres-1"));
        assert (rocket.wiki().isEmpty());
        assert (rocket.height().isPresent() && rocket.height().get().equals(19.0));
    }

    @Test
    void testOfWithValidInput() {
        Rocket rocket = Rocket.of("5,Falcon 9,\"https://en.wikipedia.org/wiki/Falcon_9\",70.0 m");
        assert (rocket.id().equals("5"));
        assert (rocket.name().equals("Falcon 9"));
        assert (rocket.wiki().isPresent() && rocket.wiki().get().equals("https://en.wikipedia.org/wiki/Falcon_9"));
        assert (rocket.height().isPresent() && rocket.height().get().equals(70.0));
    }
}