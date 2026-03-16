package bg.sofia.uni.fmi.mjt.burnout.plan;

import bg.sofia.uni.fmi.mjt.burnout.subject.SubjectRequirement;
import bg.sofia.uni.fmi.mjt.burnout.subject.UniversitySubject;

/**
 * Represents a requirement for the amount of subjects needed to be enrolled during the semester.
 *
 * @param subjects the array of all subjects that a student can enroll in a given semester
 * @param subjectRequirements the array of requirements for the subjects enrolled for the category
 * @param minimalAmountOfCredits minimum amount of credits enrolled for the category
 */
public record SemesterPlan(UniversitySubject[] subjects, SubjectRequirement[] subjectRequirements, int minimalAmountOfCredits) {
    public SemesterPlan {
        if (subjects == null) {
            throw new IllegalArgumentException("Subjects array cannot be null.");
        }
        if (subjectRequirements == null) {
            throw new IllegalArgumentException("Subject requirements array cannot be null.");
        }
        if (minimalAmountOfCredits < 0) {
            throw new IllegalArgumentException("Minimal amount of credits cannot be negative.");
        }
    }
}