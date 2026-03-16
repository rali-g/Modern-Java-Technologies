package bg.sofia.uni.fmi.mjt.file.step;

import bg.sofia.uni.fmi.mjt.file.File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UpperCaseFileTest {
    private UpperCaseFile upperCaseFile;

    @BeforeEach
    public void setUp() {
        upperCaseFile = new UpperCaseFile();
    }

    @Test
    public void testProcessNullInput() {
        assertThrows(IllegalArgumentException.class, () -> upperCaseFile.process(null));
    }

    @Test
    void testProcessFileWithNullContent() {
        File fileWithNullContent = new File("");
        fileWithNullContent.setContent(null);
        assertThrows(IllegalArgumentException.class, () -> upperCaseFile.process(fileWithNullContent));
    }


    @Test
    void testUpdatedFile() {
        File inputFile = new File("abcDefG");
        File expectedFile = new File("ABCDEFG");
        File resultFile = upperCaseFile.process(inputFile);
        assertEquals(expectedFile.getContent(), resultFile.getContent());
    }
}