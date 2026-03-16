package bg.sofia.uni.fmi.mjt.thread.embed;

import bg.sofia.uni.fmi.mjt.image.ImageHandler;
import bg.sofia.uni.fmi.mjt.task.ImageTaskWithIndex;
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

class ProducerEmbedThreadTest {

    @TempDir
    Path tempDir;

    private ImageHandler imageHandler;
    private BlockingQueue<ImageTaskWithIndex> queue;

    @BeforeEach
    void setUp() {
        imageHandler = new ImageHandler();
        queue = new ArrayBlockingQueue<>(10);
    }

    @Test
    void testProducerEmbedThreadWithValidImages() throws IOException, InterruptedException {
        BufferedImage coverImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        BufferedImage secretImage = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);

        File coverFile = tempDir.resolve("cover.png").toFile();
        File secretFile = tempDir.resolve("secret.png").toFile();

        ImageIO.write(coverImage, "png", coverFile);
        ImageIO.write(secretImage, "png", secretFile);

        ProducerEmbedThread producer = new ProducerEmbedThread(queue, coverFile, secretFile, imageHandler);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        ImageTaskWithIndex task = queue.poll(1, TimeUnit.SECONDS);
        assertNotNull(task);
        assertNotNull(task.coverImage());
        assertNotNull(task.secretImage());
        assertEquals("cover.png", task.filename());
    }

    @Test
    void testProducerEmbedThreadWithTooLargeSecret() throws IOException, InterruptedException {
        BufferedImage coverImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        BufferedImage secretImage = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);

        File coverFile = tempDir.resolve("small_cover.png").toFile();
        File secretFile = tempDir.resolve("large_secret.png").toFile();

        ImageIO.write(coverImage, "png", coverFile);
        ImageIO.write(secretImage, "png", secretFile);

        ProducerEmbedThread producer = new ProducerEmbedThread(queue, coverFile, secretFile, imageHandler);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        ImageTaskWithIndex task = queue.poll(100, TimeUnit.MILLISECONDS);
        assertNull(task);
    }

    @Test
    void testProducerEmbedThreadWithSmallImages() throws IOException, InterruptedException {
        BufferedImage coverImage = new BufferedImage(20, 20, BufferedImage.TYPE_INT_RGB);
        BufferedImage secretImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

        File coverFile = tempDir.resolve("cover.png").toFile();
        File secretFile = tempDir.resolve("secret.png").toFile();

        ImageIO.write(coverImage, "png", coverFile);
        ImageIO.write(secretImage, "png", secretFile);

        ProducerEmbedThread producer = new ProducerEmbedThread(queue, coverFile, secretFile, imageHandler);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        ImageTaskWithIndex task = queue.poll(1, TimeUnit.SECONDS);
        assertNotNull(task);
    }
}

