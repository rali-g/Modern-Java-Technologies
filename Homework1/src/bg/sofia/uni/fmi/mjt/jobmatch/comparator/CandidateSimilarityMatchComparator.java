package bg.sofia.uni.fmi.mjt.jobmatch.comparator;

import bg.sofia.uni.fmi.mjt.jobmatch.model.match.CandidateSimilarityMatch;

public class CandidateSimilarityMatchComparator extends SimilarityScoreComparator<CandidateSimilarityMatch> {
    @Override
    protected int compareSecondary(CandidateSimilarityMatch o1, CandidateSimilarityMatch o2) {
        return o1.getSimilarCandidate().getName().compareTo(o2.getSimilarCandidate().getName());
    }
}

