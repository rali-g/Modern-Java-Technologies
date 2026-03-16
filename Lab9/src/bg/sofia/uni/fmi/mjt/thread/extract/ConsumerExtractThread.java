package bg.sofia.uni.fmi.mjt.thread.extract;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.BlockingQueue;

import bg.sofia.uni.fmi.mjt.image.ImageHandler;
import bg.sofia.uni.fmi.mjt.task.ExtractTask;

public class ConsumerExtractThread implements Runnable {
    private final String outputFilePath;
    private final BlockingQueue<ExtractTask> queue;
    private final ImageHandler imageHandler;

    public ConsumerExtractThread(String outputFilePath, BlockingQueue<ExtractTask> queue,
            ImageHandler imageHandler) {
        this.outputFilePath = outputFilePath;
        this.queue = queue;
        this.imageHandler = imageHandler;
    }

    @Override
    public void run() {
        File outDir = new File(outputFilePath);
        if (!outDir.exists()) {
            outDir.mkdirs();
        }

        while (true) {
            ExtractTask task;
            try {
                task = queue.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            if (task.image() == null) {
                return;
            }

            BufferedImage extracted = extractImage(task.image());
            imageHandler.saveImage(extracted, outputFilePath, task.filename());
        }
    }

    private BufferedImage extractImage(BufferedImage source) {
        int pixelIndex = 0;

        int width = extractDimension(source, pixelIndex);
        pixelIndex += 4;

        int height = extractDimension(source, pixelIndex);
        pixelIndex += 4;

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int grayscale = extractGrayscale(source, pixelIndex);
                pixelIndex++;

                int rgb = 0xFF000000 | (grayscale << 16) | (grayscale << 8) | grayscale;
                result.setRGB(x, y, rgb);
            }
        }

        return result;
    }

    private int extractDimension(BufferedImage image, int startPixelIndex) {
        int dimension = 0;
        int width = image.getWidth();

        for (int i = 0; i < 4; i++) {
            int pixelIndex = startPixelIndex + i;
            int x = pixelIndex % width;
            int y = pixelIndex / width;

            int rgb = image.getRGB(x, y);

            int bit1 = (rgb >> 16) & 1;
            int bit2 = (rgb >> 8) & 1;
            int bit3 = rgb & 1;

            int bitOffset = 11 - (i * 3);
            dimension |= (bit1 << bitOffset);
            dimension |= (bit2 << (bitOffset - 1));
            dimension |= (bit3 << (bitOffset - 2));
        }

        return dimension;
    }

    private int extractGrayscale(BufferedImage image, int pixelIndex) {
        int width = image.getWidth();
        int x = pixelIndex % width;
        int y = pixelIndex / width;

        int rgb = image.getRGB(x, y);

        int bit1 = (rgb >> 16) & 1;
        int bit2 = (rgb >> 8) & 1;
        int bit3 = rgb & 1;

        return (bit1 << 7) | (bit2 << 6) | (bit3 << 5);
    }
}
