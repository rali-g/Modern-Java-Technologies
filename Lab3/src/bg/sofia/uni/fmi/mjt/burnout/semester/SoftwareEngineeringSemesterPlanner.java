package bg.sofia.uni.fmi.mjt.burnout.semester;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import bg.sofia.uni.fmi.mjt.burnout.comparator.SubjectCreditComparator;
import bg.sofia.uni.fmi.mjt.burnout.exception.InvalidSubjectRequirementsException;
import bg.sofia.uni.fmi.mjt.burnout.plan.SemesterPlan;
import bg.sofia.uni.fmi.mjt.burnout.subject.SubjectRequirement;
import bg.sofia.uni.fmi.mjt.burnout.subject.UniversitySubject;

public final class SoftwareEngineeringSemesterPlanner extends AbstractSemesterPlanner {
    @Override
    public UniversitySubject[] calculateSubjectList(SemesterPlan semesterPlan) throws InvalidSubjectRequirementsException {
        validateInput(semesterPlan);
        List<UniversitySubject> subjectsList = calculateSubjectsList(semesterPlan, new SubjectCreditComparator());
        return subjectsList.toArray(new UniversitySubject[0]);
    }
}
