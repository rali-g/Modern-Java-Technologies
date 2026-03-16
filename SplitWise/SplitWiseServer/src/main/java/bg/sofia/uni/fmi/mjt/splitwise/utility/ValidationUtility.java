package bg.sofia.uni.fmi.mjt.splitwise.utility;

import java.util.Set;

import bg.sofia.uni.fmi.mjt.splitwise.exception.InvalidRelationSizeException;

public final class ValidationUtility {
    private ValidationUtility() {
    }

    public static String requireNonBlankOrNull(String value, String parameterName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(parameterName + " cannot be null or blank");
        }
        return value;
    }

    public static byte[] requireNonEmptyOrNull(byte[] array, String parameterName) {
        if (array == null || array.length == 0) {
            throw new IllegalArgumentException(parameterName + " cannot be null or blank");
        }
        return array;
    }

    public static <T> T requireNonNull(T object, String parameterName) {
        if (object == null) {
            throw new IllegalArgumentException(parameterName + " cannot be null");
        }
        return object;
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

    public static <T> void requireFixedSize(Set<T> set, int expectedSize, String parameterName) {
        if (set.size() != expectedSize) {
            throw new InvalidRelationSizeException(parameterName +
                    " must contain exactly " + expectedSize + " elements");
        }
    }

    public static <T> void requireAtLeastSize(Set<T> set, int minSize, String parameterName) {
        if (set.size() < minSize) {
            throw new InvalidRelationSizeException(parameterName +
                    " must contain at least " + minSize + " elements");
        }
    }
}