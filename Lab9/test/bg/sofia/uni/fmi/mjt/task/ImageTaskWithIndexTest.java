package bg.sofia.uni.fmi.mjt.task;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class ImageTaskWithIndexTest {

    @Test
    void testImageTaskWithIndexConstructorAndGetters() {
        BufferedImage cover = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        BufferedImage secret = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);
        String filename = "test.png";

        ImageTaskWithIndex task = new ImageTaskWithIndex(cover, secret, filename);

        assertSame(cover, task.coverImage());
        assertSame(secret, task.secretImage());
        assertEquals(filename, task.filename());
    }

    @Test
    void testImageTaskWithIndexWithNullValues() {
        ImageTaskWithIndex task = new ImageTaskWithIndex(null, null, null);

        assertNull(task.coverImage());
        assertNull(task.secretImage());
        assertNull(task.filename());
    }

    @Test
    void testImageTaskWithIndexWithDifferentSizes() {
        BufferedImage cover = new BufferedImage(200, 150, BufferedImage.TYPE_INT_RGB);
        BufferedImage secret = new BufferedImage(25, 25, BufferedImage.TYPE_INT_RGB);
        String filename = "image.png";

        ImageTaskWithIndex task = new ImageTaskWithIndex(cover, secret, filename);

        assertEquals(200, task.coverImage().getWidth());
        assertEquals(150, task.coverImage().getHeight());
        assertEquals(25, task.secretImage().getWidth());
        assertEquals(25, task.secretImage().getHeight());
    }

    @Test
    void testImageTaskWithIndexFilename() {
        BufferedImage cover = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        BufferedImage secret = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);

        ImageTaskWithIndex task = new ImageTaskWithIndex(cover, secret, "myfile.png");

        assertEquals("myfile.png", task.filename());
    }
}

