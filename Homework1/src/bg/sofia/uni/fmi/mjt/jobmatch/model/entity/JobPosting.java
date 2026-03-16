package bg.sofia.uni.fmi.mjt.jobmatch.model.entity;

import java.util.Set;

import bg.sofia.uni.fmi.mjt.jobmatch.utility.ValidationUtility;

public class JobPosting {
    private final String id;
    private final String title;
    private final String employerEmail;
    private final Set<Skill> requiredSkills;
    private final Education requiredEducation;
    private final int requiredYearsOfExperience;
    private final double salary;

    public JobPosting(String id, String title, String employerEmail, Set<Skill> requiredSkills,
            Education requiredEducation, int requiredYearsOfExperience, double salary) {
        this.id = ValidationUtility.requireNonBlankOrNull(id, "Job ID");
        this.title = ValidationUtility.requireNonBlankOrNull(title, "Job title");
        this.employerEmail = ValidationUtility.requireNonBlankOrNull(employerEmail, "Employer email");
        this.requiredSkills = ValidationUtility.requireNonEmptyOrNull(requiredSkills, "Required skills");
        this.requiredEducation = ValidationUtility.requireNonNull(requiredEducation, "Required education");
        this.requiredYearsOfExperience = ValidationUtility.requireNonNegative(
                requiredYearsOfExperience, "Required years of experience");
        this.salary = ValidationUtility.requireNonNegative(salary, "Salary");
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getEmployerEmail() {
        return employerEmail;
    }

    public Set<Skill> getRequiredSkills() {
        return requiredSkills;
    }

    public Education getRequiredEducation() {
        return requiredEducation;
    }

    public int getRequiredYearsOfExperience() {
        return requiredYearsOfExperience;
    }

    public double getSalary() {
        return salary;
    }
}
