package bg.sofia.uni.fmi.mjt.space.mission;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import bg.sofia.uni.fmi.mjt.space.rocket.RocketStatus;

class MissionTest {
    @Test
    void testConstructor() {
        assertThrows(IllegalArgumentException.class, () -> new Mission(null, null, null,
                null, null, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new Mission("", "", "",
                null, null, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new Mission("   ", "   ", "   ",
                null, null, null, null, null));
    }

    @Test
    void testOfThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> Mission.of(null));
        assertThrows(IllegalArgumentException.class, () -> Mission.of(""));
        assertThrows(IllegalArgumentException.class, () -> Mission.of("   "));
    }

    @Test
    void testOfWithInvalidFormat() {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> Mission.of("MissionOnly"));
    }

    @Test
    void testOfWithValidInput() {
        Mission mission = Mission.of("18,CASC,\"LC-2, Xichang Satellite Launch Center, China\",\"Tue Jun 23, 2020\"," +
                "Long March 3B/E | Beidou-3 G3,StatusActive,\"29.15 \",Success");
        assert (mission.id().equals("18"));
        assert (mission.company().equals("CASC"));
        assert (mission.location().equals("LC-2, Xichang Satellite Launch Center, China"));
        assert (mission.date().equals(LocalDate.of(2020, 6, 23)));
        assert (mission.detail().rocketName().equals("Long March 3B/E"));
        assert (mission.detail().payload().equals("Beidou-3 G3"));
        assert (mission.rocketStatus().equals(RocketStatus.STATUS_ACTIVE));
        assert (mission.cost().isPresent() && mission.cost().get().equals(29.15));
        assert (mission.missionStatus().equals(MissionStatus.SUCCESS));
    }

    @Test
    void testOfWithEmptyWikiAndCost() {
        Mission mission = Mission.of("19,SpaceX,\"Cape Canaveral, FL, USA\",\"Mon Dec 21, 2020\"," +
                "Falcon 9 | GPS III SV04,StatusActive,,Success");
        assert (mission.id().equals("19"));
        assert (mission.company().equals("SpaceX"));
        assert (mission.location().equals("Cape Canaveral, FL, USA"));
        assert (mission.date().equals(LocalDate.of(2020, 12, 21)));
        assert (mission.detail().rocketName().equals("Falcon 9"));
        assert (mission.detail().payload().equals("GPS III SV04"));
        assert (mission.rocketStatus().equals(RocketStatus.STATUS_ACTIVE));
        assert (mission.cost().isEmpty());
        assert (mission.missionStatus().equals(MissionStatus.SUCCESS));
    }
}