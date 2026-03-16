package bg.sofia.uni.fmi.mjt.imagekit.algorithm.detection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;

import bg.sofia.uni.fmi.mjt.imagekit.algorithm.ImageAlgorithm;
import bg.sofia.uni.fmi.mjt.imagekit.algorithm.grayscale.LuminosityGrayscale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SobelEdgeDetectionTest {

    private SobelEdgeDetection sobelEdgeDetection;
    private ImageAlgorithm grayscaleAlgorithm;

    @BeforeEach
    void setUp() {
        grayscaleAlgorithm = new LuminosityGrayscale();
        sobelEdgeDetection = new SobelEdgeDetection(grayscaleAlgorithm);
    }

    @Test
    void testProcessReturnsNonNullImage() {
        BufferedImage inputImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        BufferedImage result = sobelEdgeDetection.process(inputImage);

        assertNotNull(result, "Processed image should not be null");
    }

    @Test
    void testProcessPreservesImageDimensions() {
        int width = 50;
        int height = 30;
        BufferedImage inputImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        BufferedImage result = sobelEdgeDetection.process(inputImage);

        assertEquals(width, result.getWidth(), "Width should be preserved");
        assertEquals(height, result.getHeight(), "Height should be preserved");
    }

    @Test
    void testProcessWithUniformImageProducesBlackImage() {
        BufferedImage inputImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                inputImage.setRGB(x, y, Color.GRAY.getRGB());
            }
        }

        BufferedImage result = sobelEdgeDetection.process(inputImage);

        int rgb = result.getRGB(5, 5);
        int value = (rgb >> 16) & 0xFF;
        assertEquals(0, value, "Uniform image should produce zero edge detection");
    }

    @Test
    void testProcessWithVerticalEdge() {
        BufferedImage inputImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 5; x++) {
                inputImage.setRGB(x, y, Color.WHITE.getRGB());
            }
            for (int x = 5; x < 10; x++) {
                inputImage.setRGB(x, y, Color.BLACK.getRGB());
            }
        }

        BufferedImage result = sobelEdgeDetection.process(inputImage);

        int edgeRgb = result.getRGB(5, 5);
        int edgeValue = (edgeRgb >> 16) & 0xFF;

        assertTrue(edgeValue > 0, "Vertical edge should be detected");
    }

}

