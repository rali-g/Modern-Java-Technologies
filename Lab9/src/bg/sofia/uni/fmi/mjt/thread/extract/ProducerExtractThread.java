package bg.sofia.uni.fmi.mjt.thread.extract;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.BlockingQueue;

import bg.sofia.uni.fmi.mjt.image.ImageHandler;
import bg.sofia.uni.fmi.mjt.task.ExtractTask;

public class ProducerExtractThread implements Runnable{
    private final BlockingQueue<ExtractTask> queue;
    private final ImageHandler imageHandler;
    private final File file;

    public ProducerExtractThread(ImageHandler imageHandler, File file, BlockingQueue<ExtractTask> queue) {
        this.imageHandler = imageHandler;
        this.file = file;
        this.queue = queue;
    }

    @Override
    public void run() {
        BufferedImage source = imageHandler.loadImage(file.toPath());

        try {
            queue.put(new ExtractTask(source, file.getName()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
