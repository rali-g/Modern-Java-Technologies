package bg.sofia.uni.fmi.mjt.jobmatch;

import bg.sofia.uni.fmi.mjt.jobmatch.matching.CosineSimilarity;
import bg.sofia.uni.fmi.mjt.jobmatch.matching.JaccardSimilarity;
import bg.sofia.uni.fmi.mjt.jobmatch.matching.SimilarityStrategy;
import bg.sofia.uni.fmi.mjt.jobmatch.model.entity.Skill;

import java.util.HashSet;
import java.util.Set;

public class SimilarityTest {

    // Test Jaccard Similarity
    public void testJaccardSimilarityPerfectMatch() {
        SimilarityStrategy jaccard = new JaccardSimilarity();

        Set<Skill> skills1 = new HashSet<>();
        skills1.add(new Skill("Java", 4));
        skills1.add(new Skill("Python", 3));

        Set<Skill> skills2 = new HashSet<>();
        skills2.add(new Skill("Java", 5));
        skills2.add(new Skill("Python", 2));

        double similarity = jaccard.calculateSimilarity(skills1, skills2);
        if (Math.abs(similarity - 1.0) > 0.001) {
            throw new AssertionError("Perfect match should have similarity 1.0, got: " + similarity);
        }
        System.out.println("✓ testJaccardSimilarityPerfectMatch passed");
    }

    public void testJaccardSimilarityPartialMatch() {
        SimilarityStrategy jaccard = new JaccardSimilarity();

        Set<Skill> candidateSkills = new HashSet<>();
        candidateSkills.add(new Skill("Java", 4));
        candidateSkills.add(new Skill("Python", 3));
        candidateSkills.add(new Skill("SQL", 2));

        Set<Skill> jobSkills = new HashSet<>();
        jobSkills.add(new Skill("Java", 5));
        jobSkills.add(new Skill("SQL", 4));
        jobSkills.add(new Skill("AWS", 3));

        // Intersection: {Java, SQL} = 2
        // Union: {Java, Python, SQL, AWS} = 4
        // Expected: 2/4 = 0.5
        double similarity = jaccard.calculateSimilarity(candidateSkills, jobSkills);
        if (Math.abs(similarity - 0.5) > 0.001) {
            throw new AssertionError("Expected 0.5, got: " + similarity);
        }
        System.out.println("✓ testJaccardSimilarityPartialMatch passed");
    }

    public void testJaccardSimilarityNoMatch() {
        SimilarityStrategy jaccard = new JaccardSimilarity();

        Set<Skill> candidateSkills = new HashSet<>();
        candidateSkills.add(new Skill("Java", 4));
        candidateSkills.add(new Skill("Python", 3));

        Set<Skill> jobSkills = new HashSet<>();
        jobSkills.add(new Skill("JavaScript", 5));
        jobSkills.add(new Skill("React", 4));

        // No intersection
        double similarity = jaccard.calculateSimilarity(candidateSkills, jobSkills);
        if (Math.abs(similarity - 0.0) > 0.001) {
            throw new AssertionError("No match should have similarity 0.0, got: " + similarity);
        }
        System.out.println("✓ testJaccardSimilarityNoMatch passed");
    }

    public void testJaccardSimilarityBothEmpty() {
        SimilarityStrategy jaccard = new JaccardSimilarity();

        Set<Skill> skills1 = new HashSet<>();
        Set<Skill> skills2 = new HashSet<>();

        double similarity = jaccard.calculateSimilarity(skills1, skills2);
        if (Math.abs(similarity - 0.0) > 0.001) {
            throw new AssertionError("Both empty sets should have similarity 0.0, got: " + similarity);
        }
        System.out.println("✓ testJaccardSimilarityBothEmpty passed");
    }

    // Test Cosine Similarity
    public void testCosineSimilarityPerfectMatch() {
        SimilarityStrategy cosine = new CosineSimilarity();

        Set<Skill> skills1 = new HashSet<>();
        skills1.add(new Skill("Java", 4));
        skills1.add(new Skill("Python", 3));

        Set<Skill> skills2 = new HashSet<>();
        skills2.add(new Skill("Java", 4));
        skills2.add(new Skill("Python", 3));

        double similarity = cosine.calculateSimilarity(skills1, skills2);
        if (Math.abs(similarity - 1.0) > 0.001) {
            throw new AssertionError("Perfect match should have similarity 1.0, got: " + similarity);
        }
        System.out.println("✓ testCosineSimilarityPerfectMatch passed");
    }

    public void testCosineSimilarityExample() {
        SimilarityStrategy cosine = new CosineSimilarity();

        Set<Skill> candidateSkills = new HashSet<>();
        candidateSkills.add(new Skill("Java", 4));
        candidateSkills.add(new Skill("Python", 3));
        candidateSkills.add(new Skill("SQL", 2));

        Set<Skill> jobSkills = new HashSet<>();
        jobSkills.add(new Skill("Java", 5));
        jobSkills.add(new Skill("Python", 2));
        jobSkills.add(new Skill("JavaScript", 3));

        // Union (sorted): [Java, JavaScript, Python, SQL]
        // Candidate vector: [4, 0, 3, 2]
        // Job vector: [5, 3, 2, 0]
        // Dot product: 4*5 + 0*3 + 3*2 + 2*0 = 20 + 0 + 6 + 0 = 26
        // ||A|| = sqrt(16 + 0 + 9 + 4) = sqrt(29) ≈ 5.385
        // ||B|| = sqrt(25 + 9 + 4 + 0) = sqrt(38) ≈ 6.164
        // Similarity = 26 / (5.385 * 6.164) ≈ 0.783

        double similarity = cosine.calculateSimilarity(candidateSkills, jobSkills);
        if (Math.abs(similarity - 0.783) > 0.01) {
            throw new AssertionError("Expected approximately 0.783, got: " + similarity);
        }
        System.out.println("✓ testCosineSimilarityExample passed");
    }

    public void testCosineSimilarityNoCommonSkills() {
        SimilarityStrategy cosine = new CosineSimilarity();

        Set<Skill> candidateSkills = new HashSet<>();
        candidateSkills.add(new Skill("Java", 4));

        Set<Skill> jobSkills = new HashSet<>();
        jobSkills.add(new Skill("Python", 5));

        // Union: [Java, Python]
        // Candidate vector: [4, 0]
        // Job vector: [0, 5]
        // Dot product: 4*0 + 0*5 = 0
        // Similarity = 0
        double similarity = cosine.calculateSimilarity(candidateSkills, jobSkills);
        if (Math.abs(similarity - 0.0) > 0.001) {
            throw new AssertionError("No common skills should have similarity 0.0, got: " + similarity);
        }
        System.out.println("✓ testCosineSimilarityNoCommonSkills passed");
    }

    public void testCosineSimilarityBothEmpty() {
        SimilarityStrategy cosine = new CosineSimilarity();

        Set<Skill> skills1 = new HashSet<>();
        Set<Skill> skills2 = new HashSet<>();

        double similarity = cosine.calculateSimilarity(skills1, skills2);
        if (Math.abs(similarity - 0.0) > 0.001) {
            throw new AssertionError("Both empty sets should have similarity 0.0, got: " + similarity);
        }
        System.out.println("✓ testCosineSimilarityBothEmpty passed");
    }

    public void testCosineSimilarityOneEmpty() {
        SimilarityStrategy cosine = new CosineSimilarity();

        Set<Skill> candidateSkills = new HashSet<>();
        candidateSkills.add(new Skill("Java", 4));

        Set<Skill> jobSkills = new HashSet<>();

        // One vector is zero, so similarity is 0
        double similarity = cosine.calculateSimilarity(candidateSkills, jobSkills);
        if (Math.abs(similarity - 0.0) > 0.001) {
            throw new AssertionError("One empty set should have similarity 0.0, got: " + similarity);
        }
        System.out.println("✓ testCosineSimilarityOneEmpty passed");
    }

    public void testCosineSimilarityConsidersLevels() {
        SimilarityStrategy cosine = new CosineSimilarity();

        // Same skills but different levels
        Set<Skill> skills1 = new HashSet<>();
        skills1.add(new Skill("Java", 5));

        Set<Skill> skills2 = new HashSet<>();
        skills2.add(new Skill("Java", 3));

        // Union: [Java]
        // Vector1: [5]
        // Vector2: [3]
        // Dot product: 15
        // ||A|| = 5, ||B|| = 3
        // Similarity = 15 / 15 = 1.0

        double similarity = cosine.calculateSimilarity(skills1, skills2);
        // Should be 1.0 since it's the same skill (cosine doesn't care about magnitude difference for single skill)
        if (Math.abs(similarity - 1.0) > 0.001) {
            throw new AssertionError("Single matching skill should have similarity 1.0, got: " + similarity);
        }
        System.out.println("✓ testCosineSimilarityConsidersLevels passed");
    }

    public void testCosineSimilarityDetailedExample() {
        SimilarityStrategy cosine = new CosineSimilarity();

        // Example from the homework description
        Set<Skill> candidateSkills = new HashSet<>();
        candidateSkills.add(new Skill("Java", 4));
        candidateSkills.add(new Skill("Python", 3));
        candidateSkills.add(new Skill("SQL", 2));

        Set<Skill> jobSkills = new HashSet<>();
        jobSkills.add(new Skill("Java", 5));
        jobSkills.add(new Skill("Python", 2));
        jobSkills.add(new Skill("JavaScript", 3));

        double similarity = cosine.calculateSimilarity(candidateSkills, jobSkills);

        // Manual calculation verification
        // Union sorted: [Java, JavaScript, Python, SQL]
        // candidateVector: [4, 0, 3, 2]
        // jobVector: [5, 3, 2, 0]
        // dot = 4*5 + 0*3 + 3*2 + 2*0 = 26
        // magA = sqrt(4^2 + 0^2 + 3^2 + 2^2) = sqrt(29) = 5.385
        // magB = sqrt(5^2 + 3^2 + 2^2 + 0^2) = sqrt(38) = 6.164
        // similarity = 26/(5.385*6.164) = 26/33.19 = 0.783

        System.out.println("Calculated similarity: " + similarity);
        if (similarity < 0.78 || similarity > 0.79) {
            throw new AssertionError("Expected approximately 0.783, got: " + similarity);
        }
        System.out.println("✓ testCosineSimilarityDetailedExample passed");
    }

    // Test skill equality (skills with same name but different levels should be equal for set operations)
    public void testSkillEquality() {
        Skill skill1 = new Skill("Java", 4);
        Skill skill2 = new Skill("Java", 5);
        Skill skill3 = new Skill("Python", 4);

        if (!skill1.equals(skill2)) {
            throw new AssertionError("Skills with same name should be equal");
        }
        if (skill1.equals(skill3)) {
            throw new AssertionError("Skills with different names should not be equal");
        }
        if (skill1.hashCode() != skill2.hashCode()) {
            throw new AssertionError("Skills with same name should have same hash code");
        }
        System.out.println("✓ testSkillEquality passed");
    }

    public static void main(String[] args) {
        SimilarityTest test = new SimilarityTest();

        System.out.println("=== Running Similarity Algorithm Tests ===\n");

        System.out.println("--- Jaccard Similarity Tests ---");
        test.testJaccardSimilarityPerfectMatch();
        test.testJaccardSimilarityPartialMatch();
        test.testJaccardSimilarityNoMatch();
        test.testJaccardSimilarityBothEmpty();

        System.out.println("\n--- Cosine Similarity Tests ---");
        test.testCosineSimilarityPerfectMatch();
        test.testCosineSimilarityExample();
        test.testCosineSimilarityNoCommonSkills();
        test.testCosineSimilarityBothEmpty();
        test.testCosineSimilarityOneEmpty();
        test.testCosineSimilarityConsidersLevels();
        test.testCosineSimilarityDetailedExample();

        System.out.println("\n--- Skill Tests ---");
        test.testSkillEquality();

        System.out.println("\n=== All Similarity Tests Passed! ===");
    }
}

