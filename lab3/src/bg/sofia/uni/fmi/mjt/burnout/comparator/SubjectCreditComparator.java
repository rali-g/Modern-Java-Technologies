package bg.sofia.uni.fmi.mjt.burnout.comparator;

import java.util.Comparator;

import bg.sofia.uni.fmi.mjt.burnout.subject.UniversitySubject;

public class SubjectCreditComparator implements Comparator<UniversitySubject> {
    @Override
    public int compare(UniversitySubject o1, UniversitySubject o2) {
        return Integer.compare(o2.credits(), o1.credits());
    }
}
