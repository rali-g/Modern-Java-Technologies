package bg.sofia.uni.fmi.mjt.space.utility;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.Optional;

public final class CSVUtility {
    private CSVUtility() {
    }

    public static final String CUSTOM_DELIMITER = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";
    public static final int SPLIT_LIMIT = -1;

    private static final DecimalFormat DOUBLE_FORMATTER = new DecimalFormat();

    static {
        DOUBLE_FORMATTER.setGroupingUsed(true);
    }

    public static Optional<Double> parseOptionalDouble(String value) {
        if (isInvalidOptional(value)) {
            return Optional.empty();
        }
        try {
            String cleanValue = value.replaceAll("\\s*m\\s*$", "").trim();
            if (cleanValue.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(DOUBLE_FORMATTER.parse(cleanValue).doubleValue());
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid double value: " + value, e);
        }
    }

    public static Optional<String> parseOptionalString(String value) {
        if (isInvalidOptional(value)) {
            return Optional.empty();
        }
        return Optional.of(value);
    }

    public static String[] removeQuotes(String[] values) {
        String[] result = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = values[i].replaceAll("^\"|\"$", "");
        }
        return result;
    }

    private static boolean isInvalidOptional(String value) {
        return value == null || value.isBlank();
    }
}
