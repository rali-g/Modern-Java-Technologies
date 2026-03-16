package bg.sofia.uni.fmi.mjt.thread.extract;

import bg.sofia.uni.fmi.mjt.image.ImageHandler;
import bg.sofia.uni.fmi.mjt.task.ExtractTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.junit.jupiter.api.Assertions.*;

class ConsumerExtractThreadTest {

    @TempDir
    Path tempDir;

    private ImageHandler imageHandler;
    private BlockingQueue<ExtractTask> queue;
    private String outputDir;

    @BeforeEach
    void setUp() {
        imageHandler = new ImageHandler();
        queue = new ArrayBlockingQueue<>(10);
        outputDir = tempDir.resolve("output").toString();
    }

    @Test
    void testConsumerExtractThreadWithPoisonPill() throws InterruptedException {
        queue.put(new ExtractTask(null, null));

        ConsumerExtractThread consumer = new ConsumerExtractThread(outputDir, queue, imageHandler);
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join(1000);

        assertFalse(thread.isAlive());
    }

    @Test
    void testConsumerExtractThreadCreatesOutputDirectory() throws InterruptedException {
        queue.put(new ExtractTask(null, null));

        ConsumerExtractThread consumer = new ConsumerExtractThread(outputDir, queue, imageHandler);
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join(1000);

        File outDir = new File(outputDir);
        assertTrue(outDir.exists());
        assertTrue(outDir.isDirectory());
    }
}

