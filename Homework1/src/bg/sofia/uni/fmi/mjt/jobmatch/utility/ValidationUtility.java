package bg.sofia.uni.fmi.mjt.jobmatch.utility;

import java.util.Set;

public final class ValidationUtility {
    private ValidationUtility() {
    }

    public static String requireNonBlankOrNull(String value, String parameterName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(parameterName + " cannot be null or blank");
        }
        return value;
    }

    public static String requireNonBlank(String value, String parameterName) {
        if (value.isBlank()) {
            throw new IllegalArgumentException(parameterName + " cannot be blank");
        }
        return value;
    }

    public static <N extends Number> N requireNonNegative(N value, String parameterName) {
        if (value.doubleValue() < 0) {
            throw new IllegalArgumentException(parameterName + " cannot be negative");
        }
        return value;
    }

    public static <N extends Number> N requirePositive(N value, String parameterName) {
        if (value.doubleValue() <= 0) {
            throw new IllegalArgumentException(parameterName + " must be positive");
        }
        return value;
    }

    public static <T> Set<T> requireNonEmptyOrNull(Set<T> set, String parameterName) {
        if (set == null || set.isEmpty()) {
            throw new IllegalArgumentException(parameterName + " cannot be null or empty");
        }
        return set;
    }

    public static <T> T requireNonNull(T object, String parameterName) {
        if (object == null) {
            throw new IllegalArgumentException(parameterName + " cannot be null");
        }
        return object;
    }

    public static <N extends Number> N requireLevelInRange(N level, int minLevel, int maxLevel, String parameterName) {
        if (level.doubleValue() < minLevel || level.doubleValue() > maxLevel) {
            throw new IllegalArgumentException(parameterName + " must be between " + minLevel + " and " + maxLevel);
        }
        return level;
    }
}

