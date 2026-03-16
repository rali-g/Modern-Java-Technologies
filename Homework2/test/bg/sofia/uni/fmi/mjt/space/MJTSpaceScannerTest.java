package bg.sofia.uni.fmi.mjt.space;

import bg.sofia.uni.fmi.mjt.space.exception.TimeFrameMismatchException;
import bg.sofia.uni.fmi.mjt.space.mission.Mission;
import bg.sofia.uni.fmi.mjt.space.mission.MissionStatus;
import bg.sofia.uni.fmi.mjt.space.rocket.Rocket;
import bg.sofia.uni.fmi.mjt.space.rocket.RocketStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MJTSpaceScannerTest {

    private MJTSpaceScanner scanner;
    private SecretKey secretKey;

    private static final String MISSIONS_DATA = """
            Unnamed: 0,Company Name,Location,Datum,Detail,Status Rocket," Rocket",Status Mission
            0,SpaceX,"LC-39A, Kennedy Space Center, Florida, USA","Fri Aug 07, 2020","Falcon 9 Block 5 | Starlink V1 L9 & BlackSky",StatusActive,"50.0 ",Success
            1,CASC,"Site 9401 (SLS-2), Jiuquan Satellite Launch Center, China","Thu Aug 06, 2020","Long March 2D | Gaofen-9 04 & Q-SAT",StatusActive,"29.75 ",Success
            2,SpaceX,"Pad A, Boca Chica, Texas, USA","Tue Aug 04, 2020","Starship Prototype | 150 Meter Hop",StatusActive,,Success
            3,Roscosmos,"Site 200/39, Baikonur Cosmodrome, Kazakhstan","Thu Jul 30, 2020","Proton-M/Briz-M | Ekspress-80 & Ekspress-103",StatusActive,"65.0 ",Success
            4,ULA,"SLC-41, Cape Canaveral AFS, Florida, USA","Thu Jul 30, 2020","Atlas V 541 | Perseverance",StatusActive,"145.0 ",Success
            5,CASC,"LC-9, Taiyuan Satellite Launch Center, China","Sat Jul 25, 2020","Long March 4B | Ziyuan-3 03",StatusActive,"64.68 ",Success
            6,Roscosmos,"Site 31/6, Baikonur Cosmodrome, Kazakhstan","Thu Jul 23, 2020","Soyuz 2.1a | Progress MS-15",StatusActive,"48.5 ",Success
            7,CASC,"LC-101, Wenchang Satellite Launch Center, China","Thu Jul 23, 2020","Long March 5 | Tianwen-1",StatusActive,,Success
            8,SpaceX,"SLC-40, Cape Canaveral AFS, Florida, USA","Mon Jul 20, 2020","Falcon 9 Block 5 | ANASIS-II",StatusActive,"50.0 ",Success
            9,JAXA,"LA-Y1, Tanegashima Space Center, Japan","Sun Jul 19, 2020","H-IIA 202 | Hope Mars Mission",StatusActive,"90.0 ",Success
            10,Northrop,"LP-0B, Wallops Flight Facility, Virginia, USA","Wed Jul 15, 2020","Minotaur IV | NROL-129",StatusActive,"46.0 ",Success
            11,ExPace,"Site 95, Jiuquan Satellite Launch Center, China","Fri Jul 10, 2020","Kuaizhou 11 | Jilin-1 02E",StatusActive,"28.3 ",Failure
            12,CASC,"LC-3, Xichang Satellite Launch Center, China","Thu Jul 09, 2020","Long March 3B/E | Apstar-6D",StatusActive,"29.15 ",Success
            13,IAI,"Pad 1, Palmachim Airbase, Israel","Mon Jul 06, 2020","Shavit-2 | Ofek-16",StatusActive,,Success
            14,SpaceX,"LC-39A, Kennedy Space Center, Florida, USA","Tue Jun 30, 2020","Falcon 9 Block 5 | GPS III SV03",StatusRetired,"50.0 ",Failure
            """;

    private static final String ROCKETS_DATA = """
            "",Name,Wiki,Rocket Height
            0,Falcon 9 Block 5,https://en.wikipedia.org/wiki/Falcon_9,70.0 m
            1,Long March 2D,https://en.wikipedia.org/wiki/Long_March_2D,41.06 m
            2,Starship Prototype,,50.0 m
            3,Proton-M/Briz-M,https://en.wikipedia.org/wiki/Proton-M,58.2 m
            4,Atlas V 541,https://en.wikipedia.org/wiki/Atlas_V,62.2 m
            5,Long March 4B,https://en.wikipedia.org/wiki/Long_March_4B,45.58 m
            6,Soyuz 2.1a,,46.3 m
            7,Long March 5,https://en.wikipedia.org/wiki/Long_March_5,56.97 m
            8,H-IIA 202,https://en.wikipedia.org/wiki/H-IIA,53.0 m
            9,Minotaur IV,https://en.wikipedia.org/wiki/Minotaur_IV,23.88 m
            10,Kuaizhou 11,,25.0 m
            11,Long March 3B/E,https://en.wikipedia.org/wiki/Long_March_3B,54.838 m
            12,Shavit-2,https://en.wikipedia.org/wiki/Shavit,
            """;

    @BeforeEach
    void setUp() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(128);
        secretKey = keyGenerator.generateKey();

        scanner = new MJTSpaceScanner(
                new StringReader(MISSIONS_DATA),
                new StringReader(ROCKETS_DATA),
                secretKey
        );
    }

    @Test
    void testGetAllMissions() {
        Collection<Mission> missions = scanner.getAllMissions();
        assertNotNull(missions, "Missions collection should not be null");
        assertEquals(15, missions.size(), "Should return all 15 missions");
    }

    @Test
    void testGetAllMissionsWithStatus() {
        Collection<Mission> successMissions = scanner.getAllMissions(MissionStatus.SUCCESS);
        assertEquals(13, successMissions.size(), "Should return 13 successful missions");

        Collection<Mission> failureMissions = scanner.getAllMissions(MissionStatus.FAILURE);
        assertEquals(2, failureMissions.size(), "Should return 2 failed missions");

        Collection<Mission> partialFailure = scanner.getAllMissions(MissionStatus.PARTIAL_FAILURE);
        assertEquals(0, partialFailure.size(), "Should return 0 partial failure missions");
    }

    @Test
    void testGetCompanyWithMostSuccessfulMissions() {
        LocalDate from = LocalDate.of(2020, 7, 1);
        LocalDate to = LocalDate.of(2020, 8, 31);

        String company = scanner.getCompanyWithMostSuccessfulMissions(from, to);
        assertEquals("CASC", company, "CASC should have the most successful missions in this period");
    }

    @Test
    void testGetCompanyWithMostSuccessfulMissionsNoMissionsInRange() {
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 12, 31);

        String company = scanner.getCompanyWithMostSuccessfulMissions(from, to);
        assertEquals("", company, "Should return empty string when no missions in range");
    }

    @Test
    void testGetCompanyWithMostSuccessfulMissionsThrowsExceptionWhenInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> scanner.getCompanyWithMostSuccessfulMissions(null, LocalDate.now()),
                "Should throw IllegalArgumentException when from date is null");
        assertThrows(TimeFrameMismatchException.class,
                () -> scanner.getCompanyWithMostSuccessfulMissions(LocalDate.of(2010, 12, 31), LocalDate.of(2010, 1, 1)),
                "Should throw TimeFrameMismatchException when to is before from");
    }

    @Test
    void testGetMissionsPerCountry() {
        Map<String, Collection<Mission>> missionsPerCountry = scanner.getMissionsPerCountry();

        assertNotNull(missionsPerCountry, "Missions per country map should not be null");
        assertTrue(missionsPerCountry.containsKey("USA"),
                "Should contain USA");
        assertTrue(missionsPerCountry.containsKey("Kazakhstan"),
                "Should contain Kazakhstan");
        assertTrue(missionsPerCountry.containsKey("China"),
                "Should contain China");

        assertEquals(6, missionsPerCountry.get("USA").size(),
                "USA should have 6 missions");
        assertEquals(2, missionsPerCountry.get("Kazakhstan").size(),
                "Kazakhstan should have 2 missions");
        assertEquals(5, missionsPerCountry.get("China").size(),
                "China should have 5 missions");
        assertEquals(5, missionsPerCountry.size(), "Should have 5 different countries (USA, China, Kazakhstan, Japan, Israel)");
    }

    @Test
    void testGetTopNLeastExpensiveMissions() {
        List<Mission> topMissions = scanner.getTopNLeastExpensiveMissions(
                3, MissionStatus.SUCCESS, RocketStatus.STATUS_ACTIVE
        );

        assertEquals(3, topMissions.size(), "Should return 3 missions");
        assertTrue(topMissions.get(0).cost().isPresent(), "First mission should have cost");
        if (topMissions.size() >= 2 && topMissions.get(0).cost().isPresent() && topMissions.get(1).cost().isPresent()) {
            assertTrue(topMissions.get(0).cost().get() <= topMissions.get(1).cost().get(),
                    "Missions should be sorted by cost ascending");
        }
        assertEquals(29.15, topMissions.get(0).cost().get(), 0.01, "Cheapest mission should be 29.15");
    }

    @Test
    void testGetTopNLeastExpensiveMissionsThrowsExceptionWhenInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> scanner.getTopNLeastExpensiveMissions(0, MissionStatus.SUCCESS, RocketStatus.STATUS_ACTIVE),
                "Should throw IllegalArgumentException when n is 0");
        assertThrows(IllegalArgumentException.class,
                () -> scanner.getTopNLeastExpensiveMissions(3, null, RocketStatus.STATUS_ACTIVE),
                "Should throw IllegalArgumentException when mission status is null");
    }

    @Test
    void testGetMostDesiredLocationForMissionsPerCompany() {
        Map<String, String> mostDesiredLocations = scanner.getMostDesiredLocationForMissionsPerCompany();

        assertNotNull(mostDesiredLocations, "Most desired locations map should not be null");
        assertEquals("LC-39A, Kennedy Space Center, Florida, USA", mostDesiredLocations.get("SpaceX"),
                "SpaceX most desired location should be LC-39A Kennedy Space Center");
        assertTrue(mostDesiredLocations.containsKey("CASC"), "Should contain CASC");
        assertTrue(mostDesiredLocations.containsKey("Roscosmos"), "Should contain Roscosmos");
        assertTrue(mostDesiredLocations.get("Roscosmos").contains("Baikonur"),
                "Roscosmos location should be a Baikonur site");
    }

    @Test
    void testGetLocationWithMostSuccessfulMissionsPerCompany() {
        LocalDate from = LocalDate.of(2020, 7, 1);
        LocalDate to = LocalDate.of(2020, 8, 31);

        Map<String, String> locations = scanner.getLocationWithMostSuccessfulMissionsPerCompany(from, to);

        assertNotNull(locations, "Locations map should not be null");
        assertTrue(locations.containsKey("SpaceX"), "Should contain SpaceX");
        assertTrue(locations.containsKey("CASC"), "Should contain CASC");
        assertTrue(locations.containsKey("Roscosmos"), "Should contain Roscosmos");
    }

    @Test
    void testGetLocationWithMostSuccessfulMissionsPerCompanyThrowsException() {
        assertThrows(TimeFrameMismatchException.class,
                () -> scanner.getLocationWithMostSuccessfulMissionsPerCompany(
                        LocalDate.of(2010, 12, 31), LocalDate.of(2010, 1, 1)
                ),
                "Should throw TimeFrameMismatchException when to is before from");
    }

    @Test
    void testGetAllRockets() {
        Collection<Rocket> rockets = scanner.getAllRockets();
        assertNotNull(rockets, "Rockets collection should not be null");
        assertEquals(13, rockets.size(), "Should return all 13 rockets");
    }

    @Test
    void testGetTopNTallestRockets() {
        List<Rocket> tallestRockets = scanner.getTopNTallestRockets(3);

        assertEquals(3, tallestRockets.size(), "Should return 3 rockets");
        assertTrue(tallestRockets.get(0).height().isPresent(), "First rocket should have height");
        if (tallestRockets.size() >= 2 && tallestRockets.get(0).height().isPresent() && tallestRockets.get(1).height().isPresent()) {
            assertTrue(tallestRockets.get(0).height().get() >= tallestRockets.get(1).height().get(),
                    "Rockets should be sorted by height descending");
        }
        assertEquals("Falcon 9 Block 5", tallestRockets.get(0).name(), "Falcon 9 Block 5 should be the tallest");
    }

    @Test
    void testGetTopNTallestRocketsThrowsExceptionWhenInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> scanner.getTopNTallestRockets(0),
                "Should throw IllegalArgumentException when n is 0");
    }

    @Test
    void testGetWikiPageForRocket() {
        Map<String, Optional<String>> wikiPages = scanner.getWikiPageForRocket();

        assertNotNull(wikiPages, "Wiki pages map should not be null");
        assertEquals(13, wikiPages.size(), "Should contain all 13 rockets");
        assertTrue(wikiPages.containsKey("Falcon 9 Block 5"), "Should contain Falcon 9 Block 5");
        assertTrue(wikiPages.containsKey("Long March 2D"), "Should contain Long March 2D");
        assertTrue(wikiPages.containsKey("Starship Prototype"), "Should contain Starship Prototype");
        assertTrue(wikiPages.get("Falcon 9 Block 5").isPresent(), "Falcon 9 Block 5 should have wiki page");
        assertEquals("https://en.wikipedia.org/wiki/Falcon_9", wikiPages.get("Falcon 9 Block 5").get(),
                "Falcon 9 Block 5 wiki URL should match");
        assertFalse(wikiPages.get("Starship Prototype").isPresent(),
                "Starship Prototype should not have wiki page (Optional.empty)");
    }

    @Test
    void testGetWikiPagesForRocketsUsedInMostExpensiveMissions() {
        List<String> wikiPages = scanner.getWikiPagesForRocketsUsedInMostExpensiveMissions(
                3, MissionStatus.SUCCESS, RocketStatus.STATUS_ACTIVE
        );

        assertNotNull(wikiPages, "Wiki pages list should not be null");
        assertEquals(3, wikiPages.size(), "Should return wiki pages for 3 distinct rockets");
        assertTrue(wikiPages.contains("https://en.wikipedia.org/wiki/Atlas_V"), "Should contain Atlas V wiki");
        assertTrue(wikiPages.contains("https://en.wikipedia.org/wiki/H-IIA"), "Should contain H-IIA wiki");
        assertTrue(wikiPages.contains("https://en.wikipedia.org/wiki/Proton-M"), "Should contain Proton-M wiki");
    }

    @Test
    void testGetWikiPagesForRocketsUsedInMostExpensiveMissionsThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> scanner.getWikiPagesForRocketsUsedInMostExpensiveMissions(
                        0, MissionStatus.SUCCESS, RocketStatus.STATUS_ACTIVE),
                "Should throw IllegalArgumentException when n is 0");
    }

    @Test
    void testSaveMostReliableRocket() {
        LocalDate from = LocalDate.of(2020, 7, 1);
        LocalDate to = LocalDate.of(2020, 8, 31);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        assertDoesNotThrow(() -> scanner.saveMostReliableRocket(outputStream, from, to),
                "Should not throw exception when saving most reliable rocket");

        byte[] encryptedData = outputStream.toByteArray();
        assertTrue(encryptedData.length > 0, "Encrypted data should not be empty");
    }

    @Test
    void testSaveMostReliableRocketThrowsExceptionWhenInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> scanner.saveMostReliableRocket(new ByteArrayOutputStream(), null, LocalDate.now()),
                "Should throw IllegalArgumentException when from date is null");
        assertThrows(TimeFrameMismatchException.class,
                () -> scanner.saveMostReliableRocket(new ByteArrayOutputStream(),
                        LocalDate.of(2020, 12, 31), LocalDate.of(2020, 1, 1)),
                "Should throw TimeFrameMismatchException when to is before from");
    }

    @Test
    void testWithEmptyMissionsData() {
        MJTSpaceScanner emptyScanner = new MJTSpaceScanner(
                new StringReader("id,company,location,date,detail,rocket_status,cost,mission_status\n"),
                new StringReader(ROCKETS_DATA),
                secretKey
        );

        Collection<Mission> missions = emptyScanner.getAllMissions();
        assertTrue(missions.isEmpty(), "Should return empty collection when no missions");

        Map<String, Collection<Mission>> missionsPerCountry = emptyScanner.getMissionsPerCountry();
        assertTrue(missionsPerCountry.isEmpty(), "Should return empty map when no missions");

        String company = emptyScanner.getCompanyWithMostSuccessfulMissions(
                LocalDate.of(2010, 1, 1), LocalDate.of(2010, 12, 31)
        );
        assertEquals("", company, "Should return empty string when no missions");
    }

    @Test
    void testWithEmptyRocketsData() {
        MJTSpaceScanner emptyScanner = new MJTSpaceScanner(
                new StringReader(MISSIONS_DATA),
                new StringReader("id,name,wiki,height\n"),
                secretKey
        );

        Collection<Rocket> rockets = emptyScanner.getAllRockets();
        assertTrue(rockets.isEmpty(), "Should return empty collection when no rockets");

        Map<String, Optional<String>> wikiPages = emptyScanner.getWikiPageForRocket();
        assertTrue(wikiPages.isEmpty(), "Should return empty map when no rockets");
    }
}

