package bg.sofia.uni.fmi.mjt.jobmatch.model.match;

import bg.sofia.uni.fmi.mjt.jobmatch.utility.ValidationUtility;

public record SkillRecommendation(String skillName, double improvementScore) implements
        Comparable<SkillRecommendation> {
    public SkillRecommendation {
        ValidationUtility.requireNonBlankOrNull(skillName, "Skill Name");
        ValidationUtility.requireNonNegative(improvementScore, "Improvement Score");
    }

    @Override
    public int compareTo(SkillRecommendation o) {
        int result = Double.compare(o.improvementScore, this.improvementScore);
        if (result == 0) {
            return this.skillName.compareTo(o.skillName);
        }
        return result;
    }
}
