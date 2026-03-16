package bg.sofia.uni.fmi.mjt.jobmatch.comparator;

import bg.sofia.uni.fmi.mjt.jobmatch.model.match.CandidateJobMatch;

public class JobPostingMatchComparator extends SimilarityScoreComparator<CandidateJobMatch> {
    @Override
    protected int compareSecondary(CandidateJobMatch o1, CandidateJobMatch o2) {
        return o1.getJobPosting().getTitle().compareTo(o2.getJobPosting().getTitle());
    }
}

