package bg.sofia.uni.fmi.mjt.jobmatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import bg.sofia.uni.fmi.mjt.jobmatch.api.JobMatchAPI;
import bg.sofia.uni.fmi.mjt.jobmatch.comparator.CandidateJobMatchComparator;
import bg.sofia.uni.fmi.mjt.jobmatch.comparator.CandidateSimilarityMatchComparator;
import bg.sofia.uni.fmi.mjt.jobmatch.comparator.JobPostingMatchComparator;
import bg.sofia.uni.fmi.mjt.jobmatch.exceptions.CandidateNotFoundException;
import bg.sofia.uni.fmi.mjt.jobmatch.exceptions.JobPostingNotFoundException;
import bg.sofia.uni.fmi.mjt.jobmatch.exceptions.UserAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.jobmatch.exceptions.UserNotFoundException;
import bg.sofia.uni.fmi.mjt.jobmatch.matching.CosineSimilarity;
import bg.sofia.uni.fmi.mjt.jobmatch.matching.SimilarityStrategy;
import bg.sofia.uni.fmi.mjt.jobmatch.model.PlatformStatistics;
import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.Candidate;
import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.Employer;
import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.JobPosting;
import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.Pair;
import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.Skill;
import bg.sofia.uni.fmi.mjt.jobmatch.model.match.CandidateJobMatch;
import bg.sofia.uni.fmi.mjt.jobmatch.model.match.CandidateSimilarityMatch;
import bg.sofia.uni.fmi.mjt.jobmatch.model.match.SkillRecommendation;
import bg.sofia.uni.fmi.mjt.jobmatch.utility.ValidationUtility;

public class JobMatch implements JobMatchAPI {
    private static final SimilarityStrategy DEFAULT_SIMILARITY_STRATEGY = new CosineSimilarity();

    private final List<Candidate> candidates = new ArrayList<>();
    private final List<Employer> employers = new ArrayList<>();
    private final List<JobPosting> jobPostings = new ArrayList<>();

    @Override
    public Candidate registerCandidate(Candidate candidate) {
        ValidationUtility.requireNonNull(candidate, "Candidate");
        validateCandidateEmail(candidate.getEmail());
        candidates.add(candidate);
        return candidate;
    }

    @Override
    public Employer registerEmployer(Employer employer) {
        ValidationUtility.requireNonNull(employer, "Employer");
        validateEmployerEmail(employer.email());
        employers.add(employer);
        return employer;
    }

    @Override
    public JobPosting postJobPosting(JobPosting jobPosting) {
        ValidationUtility.requireNonNull(jobPosting, "Job posting");
        validateJobPostingEmail(jobPosting.getEmployerEmail());
        jobPostings.add(jobPosting);
        return jobPosting;
    }

    @Override
    public List<CandidateJobMatch> findTopNCandidatesForJob(String jobPostingId,
            int limit, SimilarityStrategy strategy) {
        ValidationUtility.requireNonBlankOrNull(jobPostingId, "Job posting ID");
        validateLimitAndStrategy(limit, strategy);
        JobPosting jobPosting = getJobPosting(jobPostingId);

        List<CandidateJobMatch> jobMatches = getMatchingJobPostings(strategy, jobPosting);
        jobMatches.sort(new CandidateJobMatchComparator());
        return getTopNMatches(jobMatches, limit);
    }

    @Override
    public List<CandidateJobMatch> findTopNJobsForCandidate(String candidateEmail,
            int limit, SimilarityStrategy strategy) {
        ValidationUtility.requireNonBlankOrNull(candidateEmail, "Candidate email");
        validateLimitAndStrategy(limit, strategy);
        Candidate candidate = getCandidate(candidateEmail);

        List<CandidateJobMatch> jobMatches = getMatchingCandidates(strategy, candidate);
        jobMatches.sort(new JobPostingMatchComparator());
        return getTopNMatches(jobMatches, limit);
    }

    @Override
    public List<CandidateSimilarityMatch> findSimilarCandidates(String candidateEmail,
            int limit, SimilarityStrategy strategy) {
        ValidationUtility.requireNonBlankOrNull(candidateEmail, "Candidate email");
        validateLimitAndStrategy(limit, strategy);
        Candidate candidate = getCandidate(candidateEmail);

        List<CandidateSimilarityMatch> similarCandidates = getSimilarCandidates(strategy, candidate);
        similarCandidates.sort(new CandidateSimilarityMatchComparator());
        return getTopNMatches(similarCandidates, limit);
    }

    @Override
    public List<SkillRecommendation> getSkillRecommendationsForCandidate(String candidateEmail, int limit) {
        ValidationUtility.requireNonBlankOrNull(candidateEmail, "Candidate email");
        ValidationUtility.requirePositive(limit, "Limit");
        Candidate candidate = getCandidate(candidateEmail);
        double[] initialSimilarities = getSimilarities(DEFAULT_SIMILARITY_STRATEGY, candidate);

        Set<String> candidateSkills = getCandidateSkills(candidate);
        Map<String, Integer> missingSkills = getMissingSkills(candidateSkills);
        List<Skill> newSkills = calculateNewSkills(missingSkills);

        List<SkillRecommendation> recommendations = new ArrayList<>();

        for (Skill skill : newSkills) {
            recommendations.add(calculateRecommendationForSkill(
                    skill, initialSimilarities, candidate));
        }
        Collections.sort(recommendations);
        return getTopNMatches(recommendations, limit);
    }

    @Override
    public PlatformStatistics getPlatformStatistics() {
        return new PlatformStatistics(
                candidates.size(),
                employers.size(),
                jobPostings.size(),
                mostCommonSkillName(),
                getHighestPaidJobTitle()
        );
    }

    private String getHighestPaidJobTitle() {
        if (jobPostings.isEmpty()) {
            return null;
        }
        List<Pair<String, Double>> jobTitleSalaries = new ArrayList<>();
        for (JobPosting jobPosting : jobPostings) {
            jobTitleSalaries.add(new Pair<>(jobPosting.getTitle(), jobPosting.getSalary()));
        }
        Collections.sort(jobTitleSalaries);
        return jobTitleSalaries.getFirst().first();
    }

    private String mostCommonSkillName() {
        if (candidates.isEmpty()) {
            return null;
        }
        Map<String, Integer> skillCountMap = new HashMap<>();
        for (Candidate candidate : candidates) {
            for (Skill skill : candidate.getSkills()) {
                skillCountMap.put(skill.name(),
                        skillCountMap.getOrDefault(skill.name(), 0) + 1);
            }
        }
        List<Pair<String, Integer>> skillCountList = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : skillCountMap.entrySet()) {
            skillCountList.add(new Pair<>(entry.getKey(), entry.getValue()));
        }
        Collections.sort(skillCountList);
        return skillCountList.getFirst().first();
    }

    private SkillRecommendation calculateRecommendationForSkill(Skill skill, double[] initialSimilarities,
            Candidate candidate) {
        Candidate newCandidate = new Candidate(candidate);
        newCandidate.getSkills().add(skill);
        double[] newSimilarities = getSimilarities(DEFAULT_SIMILARITY_STRATEGY, newCandidate);
        double totalImprovement = 0.0;
        for (int i = 0; i < initialSimilarities.length; i++) {
            totalImprovement += newSimilarities[i] - initialSimilarities[i];
        }
        return new SkillRecommendation(skill.name(), totalImprovement);
    }

    private List<Skill> calculateNewSkills(Map<String, Integer> missingSkills) {
        List<Skill> newSkills = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : missingSkills.entrySet()) {
            Skill skill = new Skill(entry.getKey(), entry.getValue());
            newSkills.add(skill);
        }
        return newSkills;
    }

    private Map<String, Integer> getMissingSkills(Set<String> candidateSkills) {
        Map<String, Integer> missingSkills = new HashMap<>();
        for (JobPosting jobPosting : jobPostings) {
            for (Skill skill : jobPosting.getRequiredSkills()) {
                if (!candidateSkills.contains(skill.name())) {
                    if (!missingSkills.containsKey(skill.name()) ||
                            missingSkills.get(skill.name()) < skill.level()) {
                        missingSkills.put(skill.name(), skill.level());
                    }
                }
            }
        }
        return missingSkills;
    }

    private Set<String> getCandidateSkills(Candidate candidate) {
        Set<String> skillNames = new HashSet<>();
        for (var skill : candidate.getSkills()) {
            skillNames.add(skill.name());
        }
        return skillNames;
    }

    private double[] getSimilarities(SimilarityStrategy strategy, Candidate candidate) {
        double[] similarities = new double[jobPostings.size()];
        for (int i = 0; i < jobPostings.size(); i++) {
            double similarityScore = strategy.calculateSimilarity(candidate.getSkills(),
                    jobPostings.get(i).getRequiredSkills());
            similarities[i] = similarityScore;
        }
        return similarities;
    }

    private List<CandidateSimilarityMatch> getSimilarCandidates(SimilarityStrategy strategy, Candidate candidate) {
        List<CandidateSimilarityMatch> candidateMatches = new ArrayList<>();
        for (Candidate otherCandidate : candidates) {
            if (!otherCandidate.getEmail().equals(candidate.getEmail())) {
                double similarityScore = strategy.calculateSimilarity(
                        candidate.getSkills(), otherCandidate.getSkills());
                if (similarityScore > 0) {
                    CandidateSimilarityMatch match = new CandidateSimilarityMatch(candidate,
                            otherCandidate, similarityScore);
                    candidateMatches.add(match);
                }
            }
        }
        return candidateMatches;
    }

    private List<CandidateJobMatch> getMatchingJobPostings(SimilarityStrategy strategy, JobPosting jobPosting) {
        List<CandidateJobMatch> jobMatches = new ArrayList<>();
        for (Candidate candidate : candidates) {
            addMatchIfSimilar(jobMatches, candidate, jobPosting, strategy);
        }
        return jobMatches;
    }

    private List<CandidateJobMatch> getMatchingCandidates(SimilarityStrategy strategy, Candidate candidate) {
        List<CandidateJobMatch> jobMatches = new ArrayList<>();
        for (JobPosting jobPosting : jobPostings) {
            addMatchIfSimilar(jobMatches, candidate, jobPosting, strategy);
        }
        return jobMatches;
    }

    private void addMatchIfSimilar(List<CandidateJobMatch> jobMatches, Candidate candidate,
            JobPosting jobPosting, SimilarityStrategy strategy) {
        double similarityScore = strategy.calculateSimilarity(candidate.getSkills(),
                jobPosting.getRequiredSkills());
        if (similarityScore > 0) {
            CandidateJobMatch match = new CandidateJobMatch(candidate, jobPosting, similarityScore);
            jobMatches.add(match);
        }
    }

    private <T> List<T> getTopNMatches(List<T> matches, int limit) {
        if (matches.size() <= limit) {
            return Collections.unmodifiableList(matches);
        }
        return Collections.unmodifiableList(matches.subList(0, limit));
    }

    private void validateLimitAndStrategy(int limit, SimilarityStrategy strategy) {
        ValidationUtility.requirePositive(limit, "Limit");
        ValidationUtility.requireNonNull(strategy, "Similarity strategy");
    }

    private void validateCandidateEmail(String candidateEmail) {
        for (Candidate candidate : candidates) {
            if (candidate.getEmail().equals(candidateEmail)) {
                throw new UserAlreadyExistsException("Candidate with this email already exists.");
            }
        }
    }

    private void validateEmployerEmail(String email) {
        for (Employer employer : employers) {
            if (employer.email().equals(email)) {
                throw new UserAlreadyExistsException("Employer with this email already exists.");
            }
        }
    }

    private void validateJobPostingEmail(String email) {
        boolean employerExists = false;
        for (Employer employer : employers) {
            if (employer.email().equals(email)) {
                employerExists = true;
                break;
            }
        }
        if (!employerExists) {
            throw new UserNotFoundException("Employer with this email does not exist.");
        }
    }

    private JobPosting getJobPosting(String jobPostingId) {
        for (JobPosting jobPosting : jobPostings) {
            if (jobPosting.getId().equals(jobPostingId)) {
                return jobPosting;
            }
        }
        throw new JobPostingNotFoundException("Job posting with this ID does not exist.");
    }

    private Candidate getCandidate(String candidateEmail) {
        for (Candidate candidate : candidates) {
            if (candidate.getEmail().equals(candidateEmail)) {
                return candidate;
            }
        }
        throw new CandidateNotFoundException("Candidate with this email does not exist.");
    }
}
