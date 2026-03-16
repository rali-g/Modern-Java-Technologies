package bg.sofia.uni.fmi.mjt.image;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ImageHandlerTest {

    @TempDir
    Path tempDir;

    private ImageHandler imageHandler;

    @BeforeEach
    void setUp() {
        imageHandler = new ImageHandler();
    }

    @Test
    void testLoadImageSuccess() throws IOException {
        BufferedImage testImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        Path imagePath = tempDir.resolve("test.png");
        ImageIO.write(testImage, "png", imagePath.toFile());

        BufferedImage loadedImage = imageHandler.loadImage(imagePath);

        assertNotNull(loadedImage);
        assertEquals(100, loadedImage.getWidth());
        assertEquals(100, loadedImage.getHeight());
    }

    @Test
    void testSaveImageSuccess() throws IOException {
        BufferedImage testImage = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);
        String outputDir = tempDir.toString();
        String filename = "output.png";

        imageHandler.saveImage(testImage, outputDir, filename);

        File savedFile = new File(outputDir, filename);
        assertTrue(savedFile.exists());
    }
}
