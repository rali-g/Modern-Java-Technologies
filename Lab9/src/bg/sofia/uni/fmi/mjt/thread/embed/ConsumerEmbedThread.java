package bg.sofia.uni.fmi.mjt.thread.embed;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.BlockingQueue;

import bg.sofia.uni.fmi.mjt.image.ImageHandler;
import bg.sofia.uni.fmi.mjt.task.ImageTaskWithIndex;

public class ConsumerEmbedThread implements Runnable {
    private final BlockingQueue<ImageTaskWithIndex> queue;
    private final ImageHandler imageHandler;
    private final String outputDirectory;

    public ConsumerEmbedThread(BlockingQueue<ImageTaskWithIndex> queue,
            ImageHandler imageHandler, String outputDirectory) {
        this.queue = queue;
        this.imageHandler = imageHandler;
        this.outputDirectory = outputDirectory;
    }

    @Override
    public void run() {
        File outDir = new File(outputDirectory);
        if (!outDir.exists()) {
            outDir.mkdirs();
        }

        while (true) {
            ImageTaskWithIndex task;
            try {
                task = queue.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            if (task.coverImage() == null && task.secretImage() == null) {
                return;
            }

            BufferedImage embedded = embedImage(task.coverImage(), task.secretImage());
            imageHandler.saveImage(embedded, outputDirectory, task.filename());
        }
    }

    private BufferedImage embedImage(BufferedImage cover, BufferedImage secret) {
        BufferedImage result = new BufferedImage(cover.getWidth(), cover.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < cover.getHeight(); y++) {
            for (int x = 0; x < cover.getWidth(); x++) {
                result.setRGB(x, y, cover.getRGB(x, y));
            }
        }

        int pixelIndex = 0;

        pixelIndex = embedDimension(result, pixelIndex, secret.getWidth());

        pixelIndex = embedDimension(result, pixelIndex, secret.getHeight());

        for (int y = 0; y < secret.getHeight(); y++) {
            for (int x = 0; x < secret.getWidth(); x++) {
                int rgb = secret.getRGB(x, y);
                int grayscale = calculateGrayscale(rgb);
                pixelIndex = embedGrayscale(result, pixelIndex, grayscale);
            }
        }

        return result;
    }

    private int embedDimension(BufferedImage image, int startPixelIndex, int dimension) {
        int width = image.getWidth();

        for (int i = 0; i < 4; i++) {
            int pixelIndex = startPixelIndex + i;
            int x = pixelIndex % width;
            int y = pixelIndex / width;

            int rgb = image.getRGB(x, y);

            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;

            int bitOffset = 11 - (i * 3);
            int bit1 = (dimension >> bitOffset) & 1;
            int bit2 = (dimension >> (bitOffset - 1)) & 1;
            int bit3 = (dimension >> (bitOffset - 2)) & 1;

            r = (r & 0xFE) | bit1;
            g = (g & 0xFE) | bit2;
            b = (b & 0xFE) | bit3;

            int newRgb = 0xFF000000 | (r << 16) | (g << 8) | b;
            image.setRGB(x, y, newRgb);
        }

        return startPixelIndex + 4;
    }

    private int embedGrayscale(BufferedImage image, int pixelIndex, int grayscale) {
        int width = image.getWidth();
        int x = pixelIndex % width;
        int y = pixelIndex / width;

        int rgb = image.getRGB(x, y);

        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;

        int bit1 = (grayscale >> 7) & 1;
        int bit2 = (grayscale >> 6) & 1;
        int bit3 = (grayscale >> 5) & 1;

        r = (r & 0xFE) | bit1;
        g = (g & 0xFE) | bit2;
        b = (b & 0xFE) | bit3;

        int newRgb = 0xFF000000 | (r << 16) | (g << 8) | b;
        image.setRGB(x, y, newRgb);

        return pixelIndex + 1;
    }

    private int calculateGrayscale(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;

        return (r + g + b) / 3;
    }
}
