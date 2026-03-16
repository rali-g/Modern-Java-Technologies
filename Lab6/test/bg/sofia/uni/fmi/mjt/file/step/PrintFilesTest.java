package bg.sofia.uni.fmi.mjt.file.step;

import bg.sofia.uni.fmi.mjt.file.File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;

class PrintFilesTest {
    private PrintFiles printFiles = new PrintFiles();

    @BeforeEach
    void setUp() {
        printFiles = new PrintFiles();
    }

    @Test
    void testInputIsNull() {
        assertThrows(IllegalArgumentException.class, () -> printFiles.process(null));
    }

    @Test
    void testPrintFiles() {
        Collection<File> files = new ArrayList<>();
        files.add(new File("File 1 content"));
        files.add(new File("File 2 content"));
        files.add(new File("File 3 content"));
        assertDoesNotThrow(() -> printFiles.process(files));
        assertEquals(files, printFiles.process(files));
    }
}