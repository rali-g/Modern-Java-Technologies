package bg.sofia.uni.fmi.mjt.jobmatch.matching;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import bg.sofia.uni.fmi.mjt.jobmatch.comparator.SkillNameComparator;
import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.Skill;

public class CosineSimilarity implements SimilarityStrategy {
    public CosineSimilarity() {
    }

    @Override
    public double calculateSimilarity(Set<Skill> candidateSkills, Set<Skill> jobSkills) {
        if (candidateSkills.isEmpty() && jobSkills.isEmpty()) {
            return 0.0;
        }

        Set<Skill> union = new HashSet<>(candidateSkills);
        union.addAll(jobSkills);

        List<Skill> sortedUnion = sortSkills(union);
        List<Skill> sortedCandidateSkills = sortSkills(candidateSkills);
        List<Skill> sortedJobSkills = sortSkills(jobSkills);

        int[] candidates = generateVector(sortedUnion, sortedCandidateSkills);
        int[] jobs = generateVector(sortedUnion, sortedJobSkills);

        double dotProduct = calculateDotProduct(candidates, jobs);
        double magnitudeA = calculateMagnitude(candidates);
        double magnitudeB = calculateMagnitude(jobs);

        if (magnitudeA == 0 || magnitudeB == 0) {
            return 0.0;
        }

        return dotProduct / (magnitudeA * magnitudeB);
    }

    private List<Skill> sortSkills(Set<Skill> skills) {
        List<Skill> sortedSkills = new ArrayList<>(skills);
        sortedSkills.sort(new SkillNameComparator());
        return sortedSkills;
    }

    private int[] generateVector(List<Skill> sortedUnion, List<Skill> sortedSkills) {
        int[] vector = new int[sortedUnion.size()];
        int skillIndex = 0;
        for (int i = 0; i < sortedUnion.size(); i++) {
            if (skillIndex < sortedSkills.size() &&
                    sortedUnion.get(i).name().equals(sortedSkills.get(skillIndex).name())) {
                vector[i] = sortedSkills.get(skillIndex).level();
                skillIndex++;
            } else {
                vector[i] = 0;
            }
        }
        return vector;
    }

    private double calculateDotProduct(int[] vectorA, int[] vectorB) {
        double dotProduct = 0.0;
        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
        }
        return dotProduct;
    }

    private double calculateMagnitude(int[] vector) {
        double sum = 0.0;
        for (int value : vector) {
            sum += value * value;
        }
        return Math.sqrt(sum);
    }
}
