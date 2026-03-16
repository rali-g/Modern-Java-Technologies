package bg.sofia.uni.fmi.mjt.file.step;

import bg.sofia.uni.fmi.mjt.file.File;
import bg.sofia.uni.fmi.mjt.file.exception.EmptyFileException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CheckEmptyFileTest {
    private CheckEmptyFile checkEmptyFile;

    @BeforeEach
    void setUp() {
        checkEmptyFile = new CheckEmptyFile();
    }

    @Test
    void testInputIsNull() {
        assertThrows(EmptyFileException.class, () -> checkEmptyFile.process(null));
    }

    @Test
    void testFileContentIsNull() {
        File fileWithNullContent = new File("");
        fileWithNullContent.setContent(null);
        assertThrows(EmptyFileException.class, () -> checkEmptyFile.process(fileWithNullContent));
    }

    @Test
    void testFileContentIsEmpty() {
        File emptyFile = new File("");
        assertThrows(EmptyFileException.class, () -> checkEmptyFile.process(emptyFile));
    }

    @Test
    void testReturnsTheSameFile(){
        File validFile = new File("Valid content");
        assertEquals(validFile, checkEmptyFile.process(validFile));
    }
}