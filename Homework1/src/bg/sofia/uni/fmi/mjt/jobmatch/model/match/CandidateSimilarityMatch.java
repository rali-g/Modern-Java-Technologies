package bg.sofia.uni.fmi.mjt.jobmatch.model.match;

import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.Candidate;
import bg.sofia.uni.fmi.mjt.jobmatch.utility.ValidationUtility;

public class CandidateSimilarityMatch extends AbstractCandidateMatch {
    private final Candidate targetCandidate;
    private final Candidate similarCandidate;

    public CandidateSimilarityMatch(Candidate targetCandidate, Candidate similarCandidate, double similarityScore) {
        super(similarityScore);
        this.targetCandidate = ValidationUtility.requireNonNull(targetCandidate, "Target candidate");
        this.similarCandidate = ValidationUtility.requireNonNull(similarCandidate, "Similar candidate");
    }

    public Candidate getSimilarCandidate() {
        return similarCandidate;
    }

    public Candidate getTargetCandidate() {
        return targetCandidate;
    }
}
