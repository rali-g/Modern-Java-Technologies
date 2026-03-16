package bg.sofia.uni.fmi.mjt.burnout.comparator;

import java.util.Comparator;

import bg.sofia.uni.fmi.mjt.burnout.subject.UniversitySubject;

public class SubjectRatingComparator implements Comparator<UniversitySubject> {

    @Override
    public int compare(UniversitySubject o1, UniversitySubject o2) {
        return Double.compare(o2.rating(), o1.rating());
    }
}
