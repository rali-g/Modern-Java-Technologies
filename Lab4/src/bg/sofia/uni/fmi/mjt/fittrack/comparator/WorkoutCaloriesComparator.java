package bg.sofia.uni.fmi.mjt.fittrack.comparator;

import java.util.Comparator;

import bg.sofia.uni.fmi.mjt.fittrack.workout.Workout;

public class WorkoutCaloriesComparator implements Comparator<Workout> {
    @Override
    public int compare(Workout o1, Workout o2) {
        return Integer.compare(o2.getCaloriesBurned(), o1.getCaloriesBurned());
    }
}
