package bg.sofia.uni.fmi.mjt.imagekit.algorithm.grayscale;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class LuminosityGrayscaleTest {

    private LuminosityGrayscale grayscaleAlgorithm;

    @BeforeEach
    void setUp() {
        grayscaleAlgorithm = new LuminosityGrayscale();
    }

    @Test
    void testProcessReturnsNonNullImage() {
        BufferedImage inputImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        BufferedImage result = grayscaleAlgorithm.process(inputImage);

        assertNotNull(result, "Processed image should not be null");
    }

    @Test
    void testProcessPreservesImageDimensions() {
        int width = 50;
        int height = 30;
        BufferedImage inputImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        BufferedImage result = grayscaleAlgorithm.process(inputImage);

        assertEquals(width, result.getWidth(), "Width should be preserved");
        assertEquals(height, result.getHeight(), "Height should be preserved");
    }

    @Test
    void testProcessWithPureWhiteAndBlack() {
        BufferedImage inputImage = new BufferedImage(2, 1, BufferedImage.TYPE_INT_RGB);
        inputImage.setRGB(0, 0, Color.WHITE.getRGB());
        inputImage.setRGB(1, 0, Color.BLACK.getRGB());

        BufferedImage result = grayscaleAlgorithm.process(inputImage);

        int whiteRgb = result.getRGB(0, 0);
        int whiteValue = (whiteRgb >> 16) & 0xFF;
        assertEquals(255, whiteValue, "White should remain 255");

        int blackRgb = result.getRGB(1, 0);
        int blackValue = (blackRgb >> 16) & 0xFF;
        assertEquals(0, blackValue, "Black should remain 0");
    }

    @Test
    void testProcessWithMixedColor() {
        BufferedImage inputImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        // RGB(100, 150, 200)
        int inputRgb = (100 << 16) | (150 << 8) | 200;
        inputImage.setRGB(0, 0, inputRgb);

        BufferedImage result = grayscaleAlgorithm.process(inputImage);

        int rgb = result.getRGB(0, 0);
        int red = (rgb >> 16) & 0xFF;
        int green = (rgb >> 8) & 0xFF;
        int blue = rgb & 0xFF;

        int expectedGray = Math.round(100 * 0.21f + 150 * 0.72f + 200 * 0.07f);

        assertEquals(expectedGray, red, "Red channel should match luminosity value");
        assertEquals(expectedGray, green, "Green channel should match luminosity value");
        assertEquals(expectedGray, blue, "Blue channel should match luminosity value");
    }

    @Test
    void testProcessResultIsGrayscale() {
        BufferedImage inputImage = new BufferedImage(3, 3, BufferedImage.TYPE_INT_RGB);

        inputImage.setRGB(0, 0, Color.RED.getRGB());
        inputImage.setRGB(1, 0, Color.GREEN.getRGB());
        inputImage.setRGB(2, 0, Color.BLUE.getRGB());

        BufferedImage result = grayscaleAlgorithm.process(inputImage);

        for (int i = 0; i < result.getHeight(); i++) {
            for (int j = 0; j < result.getWidth(); j++) {
                int rgb = result.getRGB(j, i);
                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;

                assertEquals(red, green, "R and G channels should be equal");
                assertEquals(green, blue, "G and B channels should be equal");
            }
        }
    }
}

