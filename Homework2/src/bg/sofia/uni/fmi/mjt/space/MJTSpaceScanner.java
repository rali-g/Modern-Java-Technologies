package bg.sofia.uni.fmi.mjt.space;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Reader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import bg.sofia.uni.fmi.mjt.space.algorithm.Rijndael;
import bg.sofia.uni.fmi.mjt.space.exception.CipherException;
import bg.sofia.uni.fmi.mjt.space.exception.SpaceScannerReadException;
import bg.sofia.uni.fmi.mjt.space.exception.TimeFrameMismatchException;
import bg.sofia.uni.fmi.mjt.space.mission.Mission;
import bg.sofia.uni.fmi.mjt.space.mission.MissionStatus;
import bg.sofia.uni.fmi.mjt.space.rocket.Rocket;
import bg.sofia.uni.fmi.mjt.space.rocket.RocketStatus;
import bg.sofia.uni.fmi.mjt.space.utility.ValidationUtility;

public class MJTSpaceScanner implements SpaceScannerAPI {
    private static final double COEFFICIENT = 2.0;
    private static final int NO_CHARACTER_FOUND = -1;
    private static final int INDEX_ONE = 1;

    private final Reader missionsReader;
    private final Reader rocketsReader;
    private final SecretKey secretKey;
    private List<Mission> missionsCache;
    private List<Rocket> rocketsCache;

    public MJTSpaceScanner(Reader missionsReader, Reader rocketsReader, SecretKey secretKey) {
        this.missionsReader = ValidationUtility.requireNonNull(missionsReader, "Missions reader");
        this.rocketsReader = ValidationUtility.requireNonNull(rocketsReader, "Rockets reader");
        this.secretKey = ValidationUtility.requireNonNull(secretKey, "Secret key");
    }

    @Override
    public Collection<Mission> getAllMissions() {
        return readMissions();
    }

    @Override
    public Collection<Mission> getAllMissions(MissionStatus missionStatus) {
        ValidationUtility.requireNonNull(missionStatus, "Mission status");
        return readMissions().stream()
                .filter(m -> m.missionStatus() == missionStatus)
                .toList();
    }

    @Override
    public String getCompanyWithMostSuccessfulMissions(LocalDate from, LocalDate to) {
        ValidationUtility.requireNonNull(from, "'from' date");
        ValidationUtility.requireNonNull(to, "'to' date");
        if (!from.isBefore(to) && !from.isEqual(to)) {
            throw new TimeFrameMismatchException("The 'to' date must be after or equal to the 'from' date.");
        }

        List<Mission> missions = readMissions();
        if (missions.isEmpty()) {
            return "";
        }

        return missions.stream()
                .filter(m -> m.missionStatus() == MissionStatus.SUCCESS)
                .filter(m -> !m.date().isBefore(from) && !m.date().isAfter(to))
                .collect(Collectors.groupingBy(Mission::company, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("");
    }

    @Override
    public Map<String, Collection<Mission>> getMissionsPerCountry() {
        return readMissions().stream()
                .collect(Collectors.groupingBy(mission -> extractCountry(mission.location())))
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public List<Mission> getTopNLeastExpensiveMissions(int n, MissionStatus missionStatus,
            RocketStatus rocketStatus) {
        ValidationUtility.requirePositive(n, "Number of missions");
        ValidationUtility.requireNonNull(missionStatus, "Mission status");
        ValidationUtility.requireNonNull(rocketStatus, "Rocket status");

        return readMissions().stream()
                .filter(m -> m.missionStatus() == missionStatus)
                .filter(m -> m.rocketStatus() == rocketStatus)
                .filter(m -> m.cost().isPresent())
                .sorted(Comparator.comparingDouble((Mission m) -> m.cost().get()))
                .limit(n)
                .toList();
    }

    @Override
    public Map<String, String> getMostDesiredLocationForMissionsPerCompany() {
        List<Mission> missions = readMissions();
        if (missions.isEmpty()) {
            return Map.of();
        }
        return missions.stream()
                .map(Mission::company)
                .distinct()
                .map(company -> missions.stream()
                        .filter(mission -> mission.company().equals(company))
                        .collect(Collectors.groupingBy(Mission::location, Collectors.counting()))
                        .entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(entry -> Map.entry(company, entry.getKey()))
                )
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public Map<String, String> getLocationWithMostSuccessfulMissionsPerCompany(LocalDate from, LocalDate to) {
        ValidationUtility.requireNonNull(from, "'from' date");
        ValidationUtility.requireNonNull(to, "'to' date");
        if (!from.isBefore(to) && !from.isEqual(to)) {
            throw new TimeFrameMismatchException("The 'to' date must be after or equal to the 'from' date.");
        }
        List<Mission> missions = readMissions();
        if (missions.isEmpty()) {
            return Map.of();
        }
        Set<String> companies = missions.stream()
                .map(Mission::company)
                .collect(Collectors.toSet());

        return companies.stream()
                .map(company -> missions.stream()
                        .filter(mission -> mission.company().equals(company))
                        .filter(mission -> mission.missionStatus() == MissionStatus.SUCCESS)
                        .filter(mission -> !mission.date().isBefore(from) && !mission.date().isAfter(to))
                        .collect(Collectors.groupingBy(Mission::location, Collectors.counting()))
                        .entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(entry -> Map.entry(company, entry.getKey()))
                )
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public Collection<Rocket> getAllRockets() {
        return readRockets();
    }

    @Override
    public List<Rocket> getTopNTallestRockets(int n) {
        ValidationUtility.requirePositive(n, "Number of rockets");
        return readRockets().stream()
                .filter(rocket -> rocket.height().isPresent())
                .sorted(Comparator.comparingDouble((Rocket rocket) -> rocket.height().get()).reversed())
                .limit(n)
                .toList();
    }

    @Override
    public Map<String, Optional<String>> getWikiPageForRocket() {
        List<Rocket> rockets = readRockets();
        if (rockets.isEmpty()) {
            return Map.of();
        }
        return rockets.stream()
                .collect(Collectors.toMap(Rocket::name, Rocket::wiki, (w1, w2) -> w1));
    }

    @Override
    public List<String> getWikiPagesForRocketsUsedInMostExpensiveMissions(int n, MissionStatus missionStatus,
            RocketStatus rocketStatus) {
        ValidationUtility.requirePositive(n, "Number of missions");
        ValidationUtility.requireNonNull(missionStatus, "Mission status");
        ValidationUtility.requireNonNull(rocketStatus, "Rocket status");

        List<Mission> missions = readMissions().stream()
                .filter(m -> m.missionStatus() == missionStatus)
                .filter(m -> m.rocketStatus() == rocketStatus)
                .filter(m -> m.cost().isPresent())
                .sorted(Comparator.comparingDouble((Mission m) -> m.cost().get()).reversed())
                .limit(n)
                .toList();

        Map<String, Optional<String>> rocketWikiMap = readRockets().stream()
                .collect(Collectors.toMap(Rocket::name, Rocket::wiki, (w1, w2) -> w1));

        return missions.stream()
                .map(m -> m.detail().rocketName())
                .distinct()
                .map(rocketName -> rocketWikiMap.getOrDefault(rocketName, Optional.empty()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    @Override
    public void saveMostReliableRocket(OutputStream outputStream, LocalDate from, LocalDate to) throws CipherException {
        ValidationUtility.requireNonNull(from, "'from' date");
        ValidationUtility.requireNonNull(to, "'to' date");
        ValidationUtility.requireNonNull(outputStream, "Output stream");
        if (!from.isBefore(to) && !from.isEqual(to)) {
            throw new TimeFrameMismatchException("The 'to' date must be after or equal to the 'from' date.");
        }

        String mostReliableRocket = getMostReliableRocket(from, to);

        Rijndael rijndael = new Rijndael(secretKey);
        try {
            rijndael.encrypt(new ByteArrayInputStream(mostReliableRocket.getBytes()), outputStream);
        } catch (CipherException e) {
            throw new CipherException("Error during encryption of the most reliable rocket", e);
        }
    }

    private List<Mission> readMissions() {
        if (missionsCache == null) {
            missionsCache = readData(missionsReader, missionsCache, Mission::of, "missions");
        }
        return missionsCache;
    }

    private List<Rocket> readRockets() {
        if (rocketsCache == null) {
            rocketsCache = readData(rocketsReader, rocketsCache, Rocket::of, "rockets");
        }
        return rocketsCache;
    }

    private <T> List<T> readData(Reader reader, List<T> cache, Function<String, T> parser, String dataType) {
        if (cache != null) {
            return cache;
        }

        List<T> items = new ArrayList<>();
        try (BufferedReader bufferedReader = new BufferedReader(reader)) {
            bufferedReader.readLine();

            String line;
            while ((line = bufferedReader.readLine()) != null) {
                items.add(parser.apply(line));
            }
        } catch (IOException e) {
            throw new SpaceScannerReadException("Error reading " + dataType + " data", e);
        }
        return items;
    }

    private double calculateReliability(List<Mission> missions) {
        if (missions.isEmpty()) {
            return 0.0;
        }

        long successfulMissions = missions.stream()
                .filter(m -> m.missionStatus() == MissionStatus.SUCCESS)
                .count();
        long failedMissions = missions.stream()
                .filter(m -> m.missionStatus() != MissionStatus.SUCCESS)
                .count();
        long totalMissions = missions.size();

        return (COEFFICIENT * successfulMissions + failedMissions) / (COEFFICIENT * totalMissions);
    }

    private String getMostReliableRocket(LocalDate from, LocalDate to) {
        Map<String, Double> rocketReliability = readMissions().stream()
                .filter(m -> !m.date().isBefore(from) && !m.date().isAfter(to))
                .collect(Collectors.groupingBy(
                        m -> m.detail().rocketName(),
                        Collectors.collectingAndThen(
                                Collectors.toList(), this::calculateReliability
                        )
                ));
        return rocketReliability.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("");
    }

    private String extractCountry(String location) {
        if (location == null || location.isEmpty()) {
            return "";
        }
        int lastCommaIndex = location.lastIndexOf(',');
        if (lastCommaIndex != NO_CHARACTER_FOUND && lastCommaIndex < location.length() - INDEX_ONE) {
            return location.substring(lastCommaIndex + INDEX_ONE).trim();
        }
        return location.trim();
    }
}
