package bg.sofia.uni.fmi.mjt.steganography;

import bg.sofia.uni.fmi.mjt.task.ImageTaskWithIndex;
import bg.sofia.uni.fmi.mjt.task.ExtractTask;
import bg.sofia.uni.fmi.mjt.image.ImageHandler;
import bg.sofia.uni.fmi.mjt.thread.embed.ConsumerEmbedThread;
import bg.sofia.uni.fmi.mjt.thread.embed.ProducerEmbedThread;
import bg.sofia.uni.fmi.mjt.thread.extract.ConsumerExtractThread;
import bg.sofia.uni.fmi.mjt.thread.extract.ProducerExtractThread;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.stream.Collectors;

public class ImageCodecImpl implements ImageCodec {
    private final ImageHandler imageHandler;

    public ImageCodecImpl() {
        this.imageHandler = new ImageHandler();
    }

    public ImageCodecImpl(ImageHandler imageHandler) {
        this.imageHandler = imageHandler;
    }

    @Override
    public void embedPNGImages(String coverSourceDirectory, String secretSourceDirectory, String outputDirectory) {
        List<File> coverFiles = getPNGFiles(coverSourceDirectory);
        List<File> secretFiles = getPNGFiles(secretSourceDirectory);

        int numTasks = Math.min(coverFiles.size(), secretFiles.size());
        if (numTasks == 0) {
            return;
        }

        BlockingQueue<ImageTaskWithIndex> queue =
                new ArrayBlockingQueue<>(Runtime.getRuntime().availableProcessors());

        Thread[] producers = new Thread[numTasks];
        for (int i = 0; i < numTasks; i++) {
            producers[i] = new Thread(new ProducerEmbedThread(
                    queue,
                    coverFiles.get(i),
                    secretFiles.get(i),
                    imageHandler));
            producers[i].start();
        }

        int numConsumers = Runtime.getRuntime().availableProcessors();
        Thread[] consumers = new Thread[numConsumers];
        for (int i = 0; i < numConsumers; i++) {
            consumers[i] = new Thread(new ConsumerEmbedThread(
                    queue,
                    imageHandler,
                    outputDirectory));
            consumers[i].start();
        }

        for (Thread producer : producers) {
            try {
                producer.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        for (int i = 0; i < numConsumers; i++) {
            try {
                queue.put(new ImageTaskWithIndex(null, null, null));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        for (Thread consumer : consumers) {
            try {
                consumer.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void extractPNGImages(String sourceDirectory, String outputDirectory) {
        List<File> sourceFiles = getPNGFiles(sourceDirectory);

        if (sourceFiles.isEmpty()) {
            return;
        }

        BlockingQueue<ExtractTask> queue =
                new ArrayBlockingQueue<>(Runtime.getRuntime().availableProcessors());

        Thread[] producers = new Thread[sourceFiles.size()];
        for (int i = 0; i < sourceFiles.size(); i++) {
            producers[i] = new Thread(new ProducerExtractThread(
                    imageHandler,
                    sourceFiles.get(i),
                    queue));
            producers[i].start();
        }

        int numConsumers = Runtime.getRuntime().availableProcessors();
        Thread[] consumers = new Thread[numConsumers];
        for (int i = 0; i < numConsumers; i++) {
            consumers[i] = new Thread(new ConsumerExtractThread(
                    outputDirectory,
                    queue,
                    imageHandler));
            consumers[i].start();
        }

        for (Thread producer : producers) {
            try {
                producer.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        for (int i = 0; i < numConsumers; i++) {
            try {
                queue.put(new ExtractTask(null, null));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        for (Thread consumer : consumers) {
            try {
                consumer.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private List<File> getPNGFiles(String directory) {
        File dir = new File(directory);
        File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".png"));

        if (files == null) {
            return List.of();
        }

        return Arrays.stream(files)
                .sorted(Comparator.comparing(File::getName))
                .collect(Collectors.toList());
    }
}
