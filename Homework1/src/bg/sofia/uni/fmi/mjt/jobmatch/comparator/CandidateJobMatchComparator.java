package bg.sofia.uni.fmi.mjt.jobmatch.comparator;

import bg.sofia.uni.fmi.mjt.jobmatch.model.match.CandidateJobMatch;

public class CandidateJobMatchComparator extends SimilarityScoreComparator<CandidateJobMatch> {
    @Override
    protected int compareSecondary(CandidateJobMatch o1, CandidateJobMatch o2) {
        return o1.getCandidate().getName().compareTo(o2.getCandidate().getName());
    }
}


