package bg.sofia.uni.fmi.mjt.jobmatch.model.match;

import bg.sofia.uni.fmi.mjt.jobmatch.utility.ValidationUtility;

public abstract class AbstractCandidateMatch {
    private static final int MIN_SCORE = 0;
    private static final int MAX_SCORE = 1;

    protected final double similarityScore;

    protected AbstractCandidateMatch(double similarityScore) {
        this.similarityScore = ValidationUtility.requireLevelInRange(similarityScore,
                MIN_SCORE, MAX_SCORE, "Similarity score");
    }

    public double getSimilarityScore() {
        return similarityScore;
    }
}
