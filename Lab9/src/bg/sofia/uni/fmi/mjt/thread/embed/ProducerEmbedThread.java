package bg.sofia.uni.fmi.mjt.thread.embed;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.BlockingQueue;

import bg.sofia.uni.fmi.mjt.image.ImageHandler;
import bg.sofia.uni.fmi.mjt.task.ImageTaskWithIndex;

public class ProducerEmbedThread implements Runnable {
    private static final int METADATA_PIXELS = 8;

    private final BlockingQueue<ImageTaskWithIndex> queue;
    private final File coverSourceFile;
    private final File secretSourceFile;
    private final ImageHandler imageHandler;

    public ProducerEmbedThread(BlockingQueue<ImageTaskWithIndex> queue, File coverSourceFile,
            File secretSourceFile, ImageHandler imageHandler) {
        this.queue = queue;
        this.coverSourceFile = coverSourceFile;
        this.secretSourceFile = secretSourceFile;
        this.imageHandler = imageHandler;
    }

    @Override
    public void run() {
        BufferedImage cover = imageHandler.loadImage(coverSourceFile.toPath());
        BufferedImage secret = imageHandler.loadImage(secretSourceFile.toPath());

        if (cover.getWidth() * cover.getHeight() < secret.getWidth() * secret.getHeight() + METADATA_PIXELS) {
            return;
        }

        try {
            queue.put(new ImageTaskWithIndex(cover, secret, coverSourceFile.getName()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
