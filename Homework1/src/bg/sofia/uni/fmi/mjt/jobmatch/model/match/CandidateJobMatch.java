package bg.sofia.uni.fmi.mjt.jobmatch.model.match;

import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.Candidate;
import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.JobPosting;
import bg.sofia.uni.fmi.mjt.jobmatch.utility.ValidationUtility;

public class CandidateJobMatch extends AbstractCandidateMatch {
    private final Candidate candidate;
    private final JobPosting jobPosting;

    public CandidateJobMatch(Candidate candidate, JobPosting jobPosting, double similarityScore) {
        super(similarityScore);
        this.candidate = ValidationUtility.requireNonNull(candidate, "Candidate");
        this.jobPosting = ValidationUtility.requireNonNull(jobPosting, "Job posting");
    }

    public Candidate getCandidate() {
        return candidate;
    }

    public JobPosting getJobPosting() {
        return jobPosting;
    }
}
