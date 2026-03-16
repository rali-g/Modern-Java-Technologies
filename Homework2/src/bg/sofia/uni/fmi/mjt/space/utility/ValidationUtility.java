package bg.sofia.uni.fmi.mjt.space.utility;

public final class ValidationUtility {
    private ValidationUtility() {
    }

    public static String requireNonBlankOrNull(String value, String parameterName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(parameterName + " cannot be null or blank");
        }
        return value;
    }

    public static <N extends Number> N requirePositive(N value, String parameterName) {
        if (value.doubleValue() <= 0) {
            throw new IllegalArgumentException(parameterName + " must be positive");
        }
        return value;
    }

    public static <T> T requireNonNull(T object, String parameterName) {
        if (object == null) {
            throw new IllegalArgumentException(parameterName + " cannot be null");
        }
        return object;
    }
}

