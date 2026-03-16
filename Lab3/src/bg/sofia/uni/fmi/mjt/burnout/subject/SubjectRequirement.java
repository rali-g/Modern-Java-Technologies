package bg.sofia.uni.fmi.mjt.burnout.subject;

/**
 *
 * @param category          the academic category this subject belongs to
 * @param minAmountEnrolled minimum amount of subject enrolled for the category
 */
public record SubjectRequirement(Category category, int minAmountEnrolled) {
    public SubjectRequirement {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }
        if (minAmountEnrolled < 0) {
            throw new IllegalArgumentException("Minimum amount enrolled cannot be negative.");
        }
    }
}
