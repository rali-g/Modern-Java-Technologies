package bg.sofia.uni.fmi.mjt.file.step;

import bg.sofia.uni.fmi.mjt.file.File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CountFilesTest {
    private CountFiles countFiles;

    @BeforeEach
    void setUp() {
        countFiles = new CountFiles();
    }

    @Test
    void testInputIsNull() {
        assertThrows(IllegalArgumentException.class, () -> countFiles.process(null));
    }

    @Test
    void testNumberOfFiles() {
        var files = Arrays.asList(
            new File("File 1 content"),
            new File("File 2 content"),
            new File("File 3 content")
        );

        int result = countFiles.process(files);
        assertEquals(3, result);
    }
}