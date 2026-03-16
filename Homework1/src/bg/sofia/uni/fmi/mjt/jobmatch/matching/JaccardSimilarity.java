package bg.sofia.uni.fmi.mjt.jobmatch.matching;

import java.util.HashSet;
import java.util.Set;

import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.Skill;

public class JaccardSimilarity implements SimilarityStrategy {
    public JaccardSimilarity() {
    }

    @Override
    public double calculateSimilarity(Set<Skill> candidateSkills, Set<Skill> jobSkills) {
        if (candidateSkills.isEmpty() && jobSkills.isEmpty()) {
            return 0.0;
        }
        Set<Skill> intersection = new HashSet<>(candidateSkills);
        intersection.retainAll(jobSkills);

        Set<Skill> union = new HashSet<>(candidateSkills);
        union.addAll(jobSkills);

        return (double) intersection.size() / union.size();
    }
}
