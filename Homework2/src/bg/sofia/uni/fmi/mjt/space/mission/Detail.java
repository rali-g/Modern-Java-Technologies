package bg.sofia.uni.fmi.mjt.space.mission;

import bg.sofia.uni.fmi.mjt.space.utility.ValidationUtility;

public record Detail(String rocketName, String payload) {
    private static final int LIMIT = 2;

    public Detail {
        ValidationUtility.requireNonBlankOrNull(rocketName, "Rocket name");
        ValidationUtility.requireNonBlankOrNull(payload, "Payload");
    }

    public static Detail of(String line) {
        ValidationUtility.requireNonBlankOrNull(line, "Detail line");

        String[] parts = line.split("\\|", LIMIT);
        if (parts.length < LIMIT) {
            throw new IllegalArgumentException("Invalid detail format: " + line);
        }
        int index = 0;
        String rocketName = parts[index++].trim();
        String payload = parts[index].trim();

        return new Detail(rocketName, payload);
    }
}
