package bg.sofia.uni.fmi.mjt.fittrack.workout;

import bg.sofia.uni.fmi.mjt.fittrack.exception.InvalidWorkoutException;

public abstract class AbstractWorkout {
    private static final int MAX_DIFFICULTY = 5;

    String name;
    int duration;
    int caloriesBurned;
    int difficulty;

    AbstractWorkout(String name, int duration, int caloriesBurned, int difficulty) {
        validateInput(name, duration, caloriesBurned, difficulty);
        this.name = name;
        this.duration = duration;
        this.caloriesBurned = caloriesBurned;
        this.difficulty = difficulty;
    }

    private void validateInput(String name, int duration, int caloriesBurned, int difficulty) {
        if (name == null || name.isBlank()) {
            throw new InvalidWorkoutException("Name cannot be null or blank.");
        }
        if (duration <= 0) {
            throw new InvalidWorkoutException("Duration must be positive.");
        }
        if (caloriesBurned <= 0) {
            throw new InvalidWorkoutException("Calories burned must be positive.");
        }
        if (difficulty < 1 || difficulty > MAX_DIFFICULTY) {
            throw new InvalidWorkoutException("Difficulty must be between 1 and 5.");
        }
    }
}
