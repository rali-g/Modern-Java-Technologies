package bg.sofia.uni.fmi.mjt.task;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class ExtractTaskTest {

    @Test
    void testExtractTaskConstructorAndGetters() {
        BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        String filename = "extracted.png";

        ExtractTask task = new ExtractTask(image, filename);

        assertSame(image, task.image());
        assertEquals(filename, task.filename());
    }

    @Test
    void testExtractTaskWithNullValues() {
        ExtractTask task = new ExtractTask(null, null);

        assertNull(task.image());
        assertNull(task.filename());
    }

    @Test
    void testExtractTaskWithDifferentImageSizes() {
        BufferedImage image = new BufferedImage(300, 200, BufferedImage.TYPE_INT_RGB);
        String filename = "large.png";

        ExtractTask task = new ExtractTask(image, filename);

        assertEquals(300, task.image().getWidth());
        assertEquals(200, task.image().getHeight());
        assertEquals(filename, task.filename());
    }

    @Test
    void testExtractTaskFilename() {
        BufferedImage image = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);

        ExtractTask task = new ExtractTask(image, "output.png");

        assertEquals("output.png", task.filename());
    }
}

