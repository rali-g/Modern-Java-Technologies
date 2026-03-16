package bg.sofia.uni.fmi.mjt.thread.embed;

import bg.sofia.uni.fmi.mjt.image.ImageHandler;
import bg.sofia.uni.fmi.mjt.task.ImageTaskWithIndex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.junit.jupiter.api.Assertions.*;

class ConsumerEmbedThreadTest {

    @TempDir
    Path tempDir;

    private ImageHandler imageHandler;
    private BlockingQueue<ImageTaskWithIndex> queue;
    private String outputDir;

    @BeforeEach
    void setUp() {
        imageHandler = new ImageHandler();
        queue = new ArrayBlockingQueue<>(10);
        outputDir = tempDir.resolve("output").toString();
    }

    @Test
    void testConsumerEmbedThreadWithPoisonPill() throws InterruptedException {
        queue.put(new ImageTaskWithIndex(null, null, null));

        ConsumerEmbedThread consumer = new ConsumerEmbedThread(queue, imageHandler, outputDir);
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join(1000);

        assertFalse(thread.isAlive());
    }

    @Test
    void testConsumerEmbedThreadCreatesOutputDirectory() throws InterruptedException {
        queue.put(new ImageTaskWithIndex(null, null, null));

        ConsumerEmbedThread consumer = new ConsumerEmbedThread(queue, imageHandler, outputDir);
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join(1000);

        File outDir = new File(outputDir);
        assertTrue(outDir.exists());
        assertTrue(outDir.isDirectory());
    }
}
