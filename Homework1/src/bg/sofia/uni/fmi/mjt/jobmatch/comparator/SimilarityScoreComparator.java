package bg.sofia.uni.fmi.mjt.jobmatch.comparator;

import java.util.Comparator;

import bg.sofia.uni.fmi.mjt.jobmatch.model.match.AbstractCandidateMatch;

public abstract class SimilarityScoreComparator<T extends AbstractCandidateMatch> implements Comparator<T> {
    @Override
    public int compare(T o1, T o2) {
        int result = Double.compare(o2.getSimilarityScore(), o1.getSimilarityScore());
        if (result == 0) {
            return compareSecondary(o1, o2);
        }
        return result;
    }

    protected abstract int compareSecondary(T o1, T o2);
}

