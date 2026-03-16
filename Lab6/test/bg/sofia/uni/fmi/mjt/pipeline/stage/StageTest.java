package bg.sofia.uni.fmi.mjt.pipeline.stage;

import bg.sofia.uni.fmi.mjt.file.File;
import bg.sofia.uni.fmi.mjt.file.step.SplitFile;
import bg.sofia.uni.fmi.mjt.file.step.UpperCaseFile;
import bg.sofia.uni.fmi.mjt.pipeline.step.Step;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StageTest {
    private static final Step<File, File> UPPERCASE_FILE_STEP = new UpperCaseFile();
    private Stage<File, File> stage;

    @BeforeEach
    void setUp() {
        stage = Stage.start(UPPERCASE_FILE_STEP);
    }

    @Test
    void testStartWithNull() {
        assertThrows(IllegalArgumentException.class, () -> Stage.start(null));
    }

    @Test
    void testAddStepWithNull() {
        assertThrows(IllegalArgumentException.class, () -> stage.addStep(null));
    }

    @Test
    void testExecuteWithTwoSteps() {
        Step<File, Set<File>> splitFileStep = new SplitFile();
        Stage<File, Set<File>> result  = stage.addStep(splitFileStep);
        Set<File> expected = Set.of(new File("RALI"), new File("E"), new File("TUK"));
        assertEquals(expected, result.execute(new File("rali e tuk")));
    }
}