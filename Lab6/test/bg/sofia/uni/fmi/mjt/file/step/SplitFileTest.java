package bg.sofia.uni.fmi.mjt.file.step;

import bg.sofia.uni.fmi.mjt.file.File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SplitFileTest {
    private SplitFile splitFile;

    @BeforeEach
    void setUp() {
        splitFile = new SplitFile();
    }

    @Test
    void testInputIsNull() {
        assertThrows(IllegalArgumentException.class, () -> splitFile.process(null));
    }

    @Test
    void testFileContentIsNull() {
        File fileWithNullContent = new File("");
        fileWithNullContent.setContent(null);
        assertThrows(IllegalArgumentException.class, () -> splitFile.process(fileWithNullContent));
    }

    @Test
    void testSplitContent() {
        File file = new File("This is a test content");
        Set<File> actualResult = splitFile.process(file);
        Set<File> expectedResult = Set.of(
            new File("This"),
            new File("is"),
            new File("a"),
            new File("test"),
            new File("content")
        );
        assertEquals(expectedResult, actualResult);
    }

    @Test
    void testSplitContentWithSameWords() {
        File file = new File("This a is a test test content\n\r test");
        Set<File> actualResult = splitFile.process(file);
        Set<File> expectedResult = Set.of(
                new File("This"),
                new File("is"),
                new File("a"),
                new File("test"),
                new File("content")
        );
        assertEquals(expectedResult, actualResult);
    }
}