package bg.sofia.uni.fmi.mjt.space.mission;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

import bg.sofia.uni.fmi.mjt.space.rocket.RocketStatus;
import bg.sofia.uni.fmi.mjt.space.utility.CSVUtility;
import bg.sofia.uni.fmi.mjt.space.utility.ValidationUtility;

public record Mission(String id, String company, String location, LocalDate date, Detail detail,
                      RocketStatus rocketStatus, Optional<Double> cost, MissionStatus missionStatus) {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("EEE MMM dd, yyyy", Locale.ENGLISH);

    public Mission {
        ValidationUtility.requireNonBlankOrNull(id, "Mission id");
        ValidationUtility.requireNonBlankOrNull(company, "Company");
        ValidationUtility.requireNonBlankOrNull(location, "Location");
        ValidationUtility.requireNonNull(date, "Date");
        ValidationUtility.requireNonNull(detail, "Detail");
        ValidationUtility.requireNonNull(rocketStatus, "Rocket status");
        ValidationUtility.requireNonNull(cost, "Cost");
        ValidationUtility.requireNonNull(missionStatus, "Mission status");
    }

    public static Mission of(String line) {
        ValidationUtility.requireNonBlankOrNull(line, "Mission line");

        String[] parts = CSVUtility.removeQuotes(line.split(CSVUtility.CUSTOM_DELIMITER, CSVUtility.SPLIT_LIMIT));

        int index = 0;
        String id = parts[index++].trim();
        String company = parts[index++].trim();
        String location = parts[index++].trim();
        LocalDate date = LocalDate.parse(parts[index++].trim(), FORMATTER);
        Detail detail = Detail.of(parts[index++].trim());
        RocketStatus rocketStatus = RocketStatus.fromString(parts[index++].trim());
        Optional<Double> cost = CSVUtility.parseOptionalDouble(parts[index++].trim());
        MissionStatus missionStatus = MissionStatus.fromString(parts[index].trim());

        return new Mission(id, company, location, date, detail, rocketStatus, cost, missionStatus);
    }
}
