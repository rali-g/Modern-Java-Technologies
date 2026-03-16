package bg.sofia.uni.fmi.mjt.jobmatch.model;

import bg.sofia.uni.fmi.mjt.jobmatch.utility.ValidationUtility;

public record PlatformStatistics(int totalCandidates, int totalEmployers, int totalJobPostings,
                                 String mostCommonSkillName, String highestPaidJobTitle) {
    public PlatformStatistics {
        ValidationUtility.requireNonNegative(totalCandidates, "Total Candidates");
        ValidationUtility.requireNonNegative(totalEmployers, "Total Employers");
        ValidationUtility.requireNonNegative(totalJobPostings, "Total Job Postings");
        ValidationUtility.requireNonBlank(mostCommonSkillName, "Most Common Skill Name");
        ValidationUtility.requireNonBlank(highestPaidJobTitle, "Highest Paid Job Title");
    }
}
