package bg.sofia.uni.fmi.mjt.imagekit.algorithm.grayscale;

import java.awt.image.BufferedImage;

public class LuminosityGrayscale implements GrayscaleAlgorithm {
    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;
    private static final int BYTE_MASK = 0xFF;
    private static final float RED_COEFFICIENT = 0.21f;
    private static final float GREEN_COEFFICIENT = 0.72f;
    private static final float BLUE_COEFFICIENT = 0.07f;
    private static final int MIN_PIXEL_VALUE = 0;
    private static final int MAX_PIXEL_VALUE = 255;

    public LuminosityGrayscale() {
    }

    @Override
    public BufferedImage process(BufferedImage image) {
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }
        BufferedImage grayscaleImage = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < image.getHeight(); i++) {
            for (int j = 0; j < image.getWidth(); j++) {
                int rgb = image.getRGB(j, i);
                int red = (rgb >> RED_SHIFT) & BYTE_MASK;
                int green = (rgb >> GREEN_SHIFT) & BYTE_MASK;
                int blue = rgb & BYTE_MASK;

                int greyscale = Math.round(red * RED_COEFFICIENT + green * GREEN_COEFFICIENT
                    + blue * BLUE_COEFFICIENT);
                greyscale = Math.max(MIN_PIXEL_VALUE, Math.min(MAX_PIXEL_VALUE, greyscale));
                grayscaleImage.setRGB(j, i, (greyscale << RED_SHIFT) | (greyscale << GREEN_SHIFT)
                    | greyscale);
            }
        }
        return grayscaleImage;
    }
}
