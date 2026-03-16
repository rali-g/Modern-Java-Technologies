package bg.sofia.uni.fmi.mjt.splitwise.relations.debts;

import bg.sofia.uni.fmi.mjt.splitwise.utility.ValidationUtility;

import java.util.Comparator;

public record Pair<T, U>(T first, U second) {
    private static final String FIRST = "First";
    private static final String SECOND = "Second";

    public Pair {
        ValidationUtility.requireNonNull(first, FIRST);
        ValidationUtility.requireNonNull(second, SECOND);
    }

    public static <T> Pair<T, T> sorted(T first, T second, Comparator<? super T> comparator) {
        ValidationUtility.requireNonNull(comparator, "Comparator");
        return comparator.compare(first, second) <= 0
                ? new Pair<>(first, second)
                : new Pair<>(second, first);
    }
}
