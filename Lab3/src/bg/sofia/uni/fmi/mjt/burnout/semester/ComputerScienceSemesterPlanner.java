package bg.sofia.uni.fmi.mjt.burnout.semester;

import java.util.List;

import bg.sofia.uni.fmi.mjt.burnout.comparator.SubjectRatingComparator;
import bg.sofia.uni.fmi.mjt.burnout.exception.InvalidSubjectRequirementsException;
import bg.sofia.uni.fmi.mjt.burnout.plan.SemesterPlan;
import bg.sofia.uni.fmi.mjt.burnout.subject.UniversitySubject;

public final class ComputerScienceSemesterPlanner extends AbstractSemesterPlanner {
    @Override
    public UniversitySubject[] calculateSubjectList(SemesterPlan semesterPlan) throws InvalidSubjectRequirementsException {
        validateInput(semesterPlan);
        List<UniversitySubject> subjectsList = calculateSubjectsList(semesterPlan, new SubjectRatingComparator());
        return subjectsList.toArray(new UniversitySubject[0]);
    }


}
