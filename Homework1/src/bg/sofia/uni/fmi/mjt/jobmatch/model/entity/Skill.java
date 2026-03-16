package bg.sofia.uni.fmi.mjt.jobmatch.model.entity;

import bg.sofia.uni.fmi.mjt.jobmatch.utility.ValidationUtility;

public record Skill(String name, int level) {
    private static final int MAX_LEVEL = 5;
    private static final int MIN_LEVEL = 0;

    public Skill {
        ValidationUtility.requireNonBlankOrNull(name, "Name");
        ValidationUtility.requireLevelInRange(level, MIN_LEVEL, MAX_LEVEL, "Level");
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        return name.equals(((Skill) object).name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
