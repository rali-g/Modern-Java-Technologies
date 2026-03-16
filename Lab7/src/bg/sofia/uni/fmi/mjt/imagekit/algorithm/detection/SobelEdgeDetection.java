package bg.sofia.uni.fmi.mjt.imagekit.algorithm.detection;

import java.awt.image.BufferedImage;

import bg.sofia.uni.fmi.mjt.imagekit.algorithm.ImageAlgorithm;

public class SobelEdgeDetection implements EdgeDetectionAlgorithm {
    private static final int[][] GX = { { -1, 0, 1 }, { -2, 0, 2 }, { -1, 0, 1 } };
    private static final int[][] GY = { { -1, -2, -1 }, { 0, 0, 0 }, { 1, 2, 1 } };
    private static final int MAX_PIXEL_VALUE = 255;
    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;
    private static final int BYTE_MASK = 0xFF;
    private static final int KERNEL_OFFSET_START = -1;
    private static final int KERNEL_OFFSET_END = 1;
    private static final int KERNEL_CENTER_OFFSET = 1;

    private final ImageAlgorithm grayscaleAlgorithm;

    public SobelEdgeDetection(ImageAlgorithm grayscaleAlgorithm) {
        this.grayscaleAlgorithm = grayscaleAlgorithm;
    }

    @Override
    public BufferedImage process(BufferedImage image) {
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }

        BufferedImage grayscaleImage = grayscaleAlgorithm.process(image);
        int width = grayscaleImage.getWidth();
        int height = grayscaleImage.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int edgeValue = calculateEdgeValue(grayscaleImage, x, y, width, height);
                result.setRGB(x, y, edgeValue);
            }
        }

        return result;
    }

    private int calculateEdgeValue(BufferedImage image, int x, int y, int width, int height) {
        double gxValue = 0;
        double gyValue = 0;

        for (int ky = KERNEL_OFFSET_START; ky <= KERNEL_OFFSET_END; ky++) {
            for (int kx = KERNEL_OFFSET_START; kx <= KERNEL_OFFSET_END; kx++) {
                int pixelValue = getPixelValue(image, x + kx, y + ky, width, height);
                gxValue += pixelValue * GX[ky + KERNEL_CENTER_OFFSET][kx + KERNEL_CENTER_OFFSET];
                gyValue += pixelValue * GY[ky + KERNEL_CENTER_OFFSET][kx + KERNEL_CENTER_OFFSET];
            }
        }

        double magnitude = Math.sqrt(gxValue * gxValue + gyValue * gyValue);
        int pixelValue = Math.min(MAX_PIXEL_VALUE, (int) Math.round(magnitude));
        return (pixelValue << RED_SHIFT) | (pixelValue << GREEN_SHIFT) | pixelValue;
    }

    private int getPixelValue(BufferedImage image, int x, int y, int width, int height) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            int rgb = image.getRGB(x, y);
            return (rgb >> RED_SHIFT) & BYTE_MASK;
        }
        return 0;
    }
}
