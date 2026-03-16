package bg.sofia.uni.fmi.mjt.fittrack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import bg.sofia.uni.fmi.mjt.fittrack.comparator.WorkoutCaloriesComparator;
import bg.sofia.uni.fmi.mjt.fittrack.comparator.WorkoutDifficultyComparator;
import bg.sofia.uni.fmi.mjt.fittrack.exception.OptimalPlanImpossibleException;
import bg.sofia.uni.fmi.mjt.fittrack.workout.Workout;
import bg.sofia.uni.fmi.mjt.fittrack.workout.WorkoutType;
import bg.sofia.uni.fmi.mjt.fittrack.workout.filter.WorkoutFilter;

public class FitPlanner implements FitPlannerAPI {
    private final Collection<Workout> workouts;

    public FitPlanner(Collection<Workout> workouts) {
        if (workouts == null) {
            throw new IllegalArgumentException("Workouts collection cannot be null");
        }
        this.workouts = workouts;
    }

    @Override
    public List<Workout> findWorkoutsByFilters(List<WorkoutFilter> filters) {
        if (filters == null) {
            throw new IllegalArgumentException("Filters list cannot be null");
        }
        List<Workout> filteredWorkouts = new ArrayList<>();
        for (Workout workout : workouts) {
            boolean matchesAllFilters = true;
            for (WorkoutFilter filter : filters) {
                if (!filter.matches(workout)) {
                    matchesAllFilters = false;
                    break;
                }
            }
            if (matchesAllFilters) {
                filteredWorkouts.add(workout);
            }
        }
        return Collections.unmodifiableList(filteredWorkouts);
    }

    @Override
    public List<Workout> generateOptimalWeeklyPlan(int totalMinutes) throws OptimalPlanImpossibleException {
        if (totalMinutes < 0) {
            throw new IllegalArgumentException("Total minutes cannot be negative");
        }
        if (totalMinutes == 0) {
            return Collections.emptyList();
        }
        if (workouts.isEmpty()) {
            return Collections.emptyList();
        }
        if (!isAValidPlan((List<Workout>) workouts, totalMinutes)) {
            throw new OptimalPlanImpossibleException("It's impossible to generate a plan with the given time");
        }
        List<Workout> optimalPlan = knapsackAlgorithm(totalMinutes);
        optimalPlan.sort(new WorkoutCaloriesComparator().thenComparing(new WorkoutDifficultyComparator().reversed()));
        return Collections.unmodifiableList(optimalPlan);
    }

    @Override
    public Map<WorkoutType, List<Workout>> getWorkoutsGroupedByType() {
        Map<WorkoutType, List<Workout>> groupedWorkouts = new HashMap<>();
        for (Workout workout : workouts) {
            if (!groupedWorkouts.containsKey(workout.getType())) {
                groupedWorkouts.put(workout.getType(), new ArrayList<>());
            }
            groupedWorkouts.get(workout.getType()).add(workout);
        }
        return Collections.unmodifiableMap(groupedWorkouts);
    }

    @Override
    public List<Workout> getWorkoutsSortedByCalories() {
        return getWorkoutsSortedBy(new WorkoutCaloriesComparator());
    }

    @Override
    public List<Workout> getWorkoutsSortedByDifficulty() {
        return getWorkoutsSortedBy(new WorkoutDifficultyComparator());
    }

    @Override
    public Set<Workout> getUnmodifiableWorkoutSet() {
        return Collections.unmodifiableSet(new HashSet<>(workouts));
    }

    private boolean isAValidPlan(List<Workout> workouts, int maximumTime) {
        for (Workout workout : workouts) {
            if (workout.getDuration() > maximumTime) {
                return false;
            }
        }
        return true;
    }

    private List<Workout> getWorkoutsSortedBy(Comparator<Workout> comparator) {
        List<Workout> sortedWorkouts = new ArrayList<>(workouts);
        sortedWorkouts.sort(comparator);
        return Collections.unmodifiableList(sortedWorkouts);
    }

    private List<Workout> knapsackAlgorithm(int maximumTime) {
        int[] dp = new int[maximumTime + 1];
        Map<Integer, List<Workout>> timeToWorkoutsMap = new HashMap<>();

        for (Workout workout : workouts) {
            for (int j = maximumTime; j >= workout.getDuration(); j--) {
                int currentCalories = dp[j - workout.getDuration()] + workout.getCaloriesBurned();
                if (dp[j] < currentCalories) {
                    dp[j] = currentCalories;
                    if (!timeToWorkoutsMap.containsKey(j - workout.getDuration())) {
                        timeToWorkoutsMap.put(j, new ArrayList<>());
                        timeToWorkoutsMap.get(j).add(workout);
                    } else {
                        List<Workout> updatedWorkouts =
                                new ArrayList<>(timeToWorkoutsMap.get(j - workout.getDuration()));
                        updatedWorkouts.add(workout);
                        timeToWorkoutsMap.put(j, updatedWorkouts);
                    }
                }
            }
        }
        return timeToWorkoutsMap.get(maximumTime);
    }
}
