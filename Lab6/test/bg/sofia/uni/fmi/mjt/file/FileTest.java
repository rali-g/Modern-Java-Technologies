package bg.sofia.uni.fmi.mjt.file;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileTest {
    private File file;

    @BeforeEach
    void setUp() {
        file = new File("Test content");
    }

    @Test
    void testGetContent() {
        assertEquals("Test content", file.getContent());
    }

    @Test
    void testSetContent() {
        file.setContent("New content");
        assertEquals("New content", file.getContent());
    }

    @Test
    void testEquals() {
        File sameFile = new File("Test content");
        File differentFile = new File("Different content");

        assertEquals(file, sameFile);
        assertNotEquals(file, differentFile);
        assertNotEquals(file, null);
        assertNotEquals(file, "Some String");
    }

    @Test
    void testNullContent(){
        assertThrows(IllegalArgumentException.class, () -> new File(null));
    }

    @Test
    void testHashCode() {
        File sameFile = new File("Test content");
        assertEquals(file.hashCode(), sameFile.hashCode());
    }
}