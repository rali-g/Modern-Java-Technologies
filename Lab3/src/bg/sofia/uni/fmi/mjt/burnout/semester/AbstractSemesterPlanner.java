package bg.sofia.uni.fmi.mjt.burnout.semester;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import bg.sofia.uni.fmi.mjt.burnout.exception.CryToStudentsDepartmentException;
import bg.sofia.uni.fmi.mjt.burnout.exception.DisappointmentException;
import bg.sofia.uni.fmi.mjt.burnout.exception.InvalidSubjectRequirementsException;
import bg.sofia.uni.fmi.mjt.burnout.plan.SemesterPlan;
import bg.sofia.uni.fmi.mjt.burnout.subject.Category;
import bg.sofia.uni.fmi.mjt.burnout.subject.SubjectRequirement;
import bg.sofia.uni.fmi.mjt.burnout.subject.UniversitySubject;

public abstract sealed class AbstractSemesterPlanner implements SemesterPlannerAPI
        permits ComputerScienceSemesterPlanner, SoftwareEngineeringSemesterPlanner {
    private static final int DAYS_OF_WORK_FOR_JAR = 5;
    private static final int JARS_MULTIPLIER = 2;

    @Override
    public int calculateJarCount(UniversitySubject[] subjects, int maximumSlackTime, int semesterDuration) {
        if (subjects == null || subjects.length == 0) {
            throw new IllegalArgumentException("Subjects cannot be null or empty!");
        }
        if (maximumSlackTime <= 0 || semesterDuration <= 0) {
            throw new IllegalArgumentException("Maximum slack time and semester duration must be positive integers!");
        }
        int studyTime = calculateStudyTime(subjects);
        int slackTime = calculateSlackTime(subjects);
        int jarsCount = studyTime / DAYS_OF_WORK_FOR_JAR;

        if (slackTime > maximumSlackTime) {
            throw new DisappointmentException("Exceeded maximum slack time!");
        }
        if (studyTime + slackTime > semesterDuration) {
            return jarsCount * JARS_MULTIPLIER;
        }
        return jarsCount;
    }

    protected void validateInput(SemesterPlan semesterPlan) throws InvalidSubjectRequirementsException {
        if (semesterPlan == null) {
            throw new IllegalArgumentException("Semester plan cannot be null.");
        }
        if (!areCategoriesUnique(semesterPlan.subjectRequirements())) {
            throw new InvalidSubjectRequirementsException("Subject requirements contain duplicate categories.");
        }
        int totalCredits = calculateTotalCredits(semesterPlan.subjects());
        if (totalCredits < semesterPlan.minimalAmountOfCredits()) {
            throw new CryToStudentsDepartmentException("Total credits are less than the minimal required credits.");
        }
    }

    protected List<UniversitySubject> calculateSubjectsList(SemesterPlan semesterPlan, Comparator<UniversitySubject> subjectComparator) {
        int currentCredits = 0;
        Set<Integer> usedSubjectIndexes = new HashSet<>();
        List<UniversitySubject> resultSubjects = new ArrayList<>();
        List<UniversitySubject> sortedSubjects = new ArrayList<>(List.of(semesterPlan.subjects()));
        sortedSubjects.sort(subjectComparator);
        for (SubjectRequirement requirement : semesterPlan.subjectRequirements()) {
            currentCredits += getSubjectsForCategory(requirement, sortedSubjects, resultSubjects, usedSubjectIndexes);
        }
        getRemainingCredits(resultSubjects, sortedSubjects, usedSubjectIndexes, semesterPlan.minimalAmountOfCredits(), currentCredits);
        return resultSubjects;
    }

    private int calculateStudyTime(UniversitySubject[] subjects) {
        int studyTime = 0;
        for (UniversitySubject subject : subjects) {
            studyTime += subject.neededStudyTime();
        }
        return studyTime;
    }

    private int calculateSlackTime(UniversitySubject[] subjects) {
        int slackTime = 0;
        double currentCoefficient;
        for (UniversitySubject subject : subjects) {
            currentCoefficient = subject.category().getSlackCoefficient();
            slackTime += (int) Math.ceil(subject.neededStudyTime() * currentCoefficient);
        }
        return slackTime;
    }

    private int calculateTotalCredits(UniversitySubject[] subjects) {
        int totalCredits = 0;
        for (UniversitySubject subject : subjects) {
            totalCredits += subject.credits();
        }
        return totalCredits;
    }

    private boolean areCategoriesUnique(SubjectRequirement[] subjectRequirements) {
        Set<Category> categories = new HashSet<>();
        for (SubjectRequirement requirement : subjectRequirements) {
            if (!categories.add(requirement.category())) {
                return false;
            }
        }
        return true;
    }

    private int getSubjectsForCategory(SubjectRequirement requirement, List<UniversitySubject> sortedSubjects,
            List<UniversitySubject> resultSubjects, Set<Integer> usedSubjectIndexes) {
        int requiredAmount = requirement.minAmountEnrolled();
        int currentAmount = 0;
        int currentCredits = 0;
        for (int i = 0; i < sortedSubjects.size(); i++) {
            if (currentAmount >= requiredAmount) {
                break;
            }
            if (sortedSubjects.get(i).category() == requirement.category()) {
                usedSubjectIndexes.add(i);
                resultSubjects.add(sortedSubjects.get(i));
                currentCredits += sortedSubjects.get(i).credits();
                currentAmount++;
            }
        }
        return currentCredits;
    }

    private void getRemainingCredits(List<UniversitySubject> resultSubjects, List<UniversitySubject> sortedSubjects,
            Set<Integer> usedSubjectIndexes, int totalCreditsNeeded, int currentCredits) {
        for (int i = 0; i < sortedSubjects.size(); i++) {
            if (currentCredits >= totalCreditsNeeded) {
                break;
            }
            if (!usedSubjectIndexes.contains(i)) {
                resultSubjects.add(sortedSubjects.get(i));
                currentCredits += sortedSubjects.get(i).credits();
            }
        }
    }
}
