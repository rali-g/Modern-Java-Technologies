package bg.sofia.uni.fmi.mjt.jobmatch.comparator;

import java.util.Comparator;

import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.Skill;

public class SkillNameComparator implements Comparator<Skill> {

    @Override
    public int compare(Skill o1, Skill o2) {
        return o1.name().compareTo(o2.name());
    }
}
