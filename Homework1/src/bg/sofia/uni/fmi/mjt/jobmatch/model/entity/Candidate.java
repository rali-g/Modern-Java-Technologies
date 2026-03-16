package bg.sofia.uni.fmi.mjt.jobmatch.model.entity;

import java.util.HashSet;
import java.util.Set;

import bg.sofia.uni.fmi.mjt.jobmatch.utility.ValidationUtility;

public class Candidate {
    private final String name;
    private final String email;
    private final Set<Skill> skills;
    private final Education education;
    private final int yearsOfExperience;

    public Candidate(String name, String email, Set<Skill> skills, Education education, int yearsOfExperience) {
        this.name = ValidationUtility.requireNonBlankOrNull(name, "Name");
        this.email = ValidationUtility.requireNonBlankOrNull(email, "Email");
        this.skills = ValidationUtility.requireNonEmptyOrNull(skills, "Skills");
        this.education = ValidationUtility.requireNonNull(education, "Education");
        this.yearsOfExperience = ValidationUtility.requireNonNegative(yearsOfExperience, "Years of experience");
    }

    public Candidate(Candidate other) {
        this.name = other.name;
        this.email = other.email;
        this.skills = new HashSet<>(other.skills);
        this.education = other.education;
        this.yearsOfExperience = other.yearsOfExperience;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Set<Skill> getSkills() {
        return skills;
    }

    public Education getEducation() {
        return education;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }
}
