package bg.sofia.uni.fmi.mjt.space.rocket;

import java.util.Optional;

import bg.sofia.uni.fmi.mjt.space.utility.CSVUtility;
import bg.sofia.uni.fmi.mjt.space.utility.ValidationUtility;

public record Rocket(String id, String name, Optional<String> wiki, Optional<Double> height) {
    public Rocket {
        ValidationUtility.requireNonBlankOrNull(id, "Rocket id");
        ValidationUtility.requireNonBlankOrNull(name, "Rocket name");
        ValidationUtility.requireNonNull(wiki, "Rocket wiki");
        ValidationUtility.requireNonNull(height, "Rocket height");
    }

    public static Rocket of(String line) {
        ValidationUtility.requireNonBlankOrNull(line, "Rocket line");

        String[] parts = CSVUtility.removeQuotes(line.split(CSVUtility.CUSTOM_DELIMITER, CSVUtility.SPLIT_LIMIT));
        int index = 0;
        String id = parts[index++].trim();
        String name = parts[index++].trim();
        String wikiPart = parts[index++].trim();
        Optional<String> wiki = CSVUtility.parseOptionalString(wikiPart);
        String heightPart = parts[index].trim();
        Optional<Double> height = CSVUtility.parseOptionalDouble(heightPart);

        return new Rocket(id, name, wiki, height);
    }
}
