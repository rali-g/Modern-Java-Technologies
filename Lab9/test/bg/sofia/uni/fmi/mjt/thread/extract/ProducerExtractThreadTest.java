package bg.sofia.uni.fmi.mjt.thread.extract;

import bg.sofia.uni.fmi.mjt.image.ImageHandler;
import bg.sofia.uni.fmi.mjt.task.ExtractTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ProducerExtractThreadTest {

    @TempDir
    Path tempDir;

    private ImageHandler imageHandler;
    private BlockingQueue<ExtractTask> queue;

    @BeforeEach
    void setUp() {
        imageHandler = new ImageHandler();
        queue = new ArrayBlockingQueue<>(10);
    }

    @Test
    void testProducerExtractThreadWithValidImage() throws IOException, InterruptedException {
        BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        File imageFile = tempDir.resolve("source.png").toFile();
        ImageIO.write(image, "png", imageFile);

        ProducerExtractThread producer = new ProducerExtractThread(imageHandler, imageFile, queue);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        ExtractTask task = queue.poll(1, TimeUnit.SECONDS);
        assertNotNull(task);
        assertNotNull(task.image());
        assertEquals("source.png", task.filename());
    }

    @Test
    void testProducerExtractThreadWithDifferentImageSizes() throws IOException, InterruptedException {
        BufferedImage image = new BufferedImage(200, 150, BufferedImage.TYPE_INT_RGB);
        File imageFile = tempDir.resolve("large.png").toFile();
        ImageIO.write(image, "png", imageFile);

        ProducerExtractThread producer = new ProducerExtractThread(imageHandler, imageFile, queue);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        ExtractTask task = queue.poll(1, TimeUnit.SECONDS);
        assertNotNull(task);
        assertEquals(200, task.image().getWidth());
        assertEquals(150, task.image().getHeight());
    }

    @Test
    void testProducerExtractThreadFilename() throws IOException, InterruptedException {
        BufferedImage image = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);
        File imageFile = tempDir.resolve("myfile.png").toFile();
        ImageIO.write(image, "png", imageFile);

        ProducerExtractThread producer = new ProducerExtractThread(imageHandler, imageFile, queue);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        ExtractTask task = queue.poll(1, TimeUnit.SECONDS);
        assertNotNull(task);
        assertEquals("myfile.png", task.filename());
    }

    @Test
    void testProducerExtractThreadWithSmallImage() throws IOException, InterruptedException {
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        File imageFile = tempDir.resolve("tiny.png").toFile();
        ImageIO.write(image, "png", imageFile);

        ProducerExtractThread producer = new ProducerExtractThread(imageHandler, imageFile, queue);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        ExtractTask task = queue.poll(1, TimeUnit.SECONDS);
        assertNotNull(task);
        assertEquals(1, task.image().getWidth());
        assertEquals(1, task.image().getHeight());
    }
}

