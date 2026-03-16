package bg.sofia.uni.fmi.mjt.imagekit.filesystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalFileSystemImageManagerTest {

    private LocalFileSystemImageManager imageManager;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        imageManager = new LocalFileSystemImageManager();
    }

    @Test
    void testLoadImageWithNullFileThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> imageManager.loadImage(null));
    }

    @Test
    void testLoadImageSuccessfully() throws IOException {
        BufferedImage testImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        File imageFile = tempDir.resolve("test.png").toFile();
        javax.imageio.ImageIO.write(testImage, "png", imageFile);

        BufferedImage loadedImage = imageManager.loadImage(imageFile);

        assertNotNull(loadedImage, "Loaded image should not be null");
        assertEquals(10, loadedImage.getWidth(), "Width should match");
        assertEquals(10, loadedImage.getHeight(), "Height should match");
    }

    @Test
    void testLoadImagesFromDirectoryWithNullThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> imageManager.loadImagesFromDirectory(null));
    }

    @Test
    void testLoadImagesFromDirectorySuccessfully() throws IOException {
        File dir = tempDir.toFile();

        BufferedImage img1 = new BufferedImage(5, 5, BufferedImage.TYPE_INT_RGB);
        BufferedImage img2 = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

        javax.imageio.ImageIO.write(img1, "png", new File(dir, "img1.png"));
        javax.imageio.ImageIO.write(img2, "jpg", new File(dir, "img2.jpg"));

        var images = imageManager.loadImagesFromDirectory(dir);

        assertEquals(2, images.size(), "Should load 2 images");
    }

    @Test
    void testLoadImagesFromDirectoryWithUnsupportedFormatThrowsException() throws IOException {
        File dir = tempDir.toFile();

        BufferedImage img = new BufferedImage(5, 5, BufferedImage.TYPE_INT_RGB);
        javax.imageio.ImageIO.write(img, "png", new File(dir, "valid.png"));

        File txtFile = new File(dir, "invalid.txt");
        Files.writeString(txtFile.toPath(), "not an image");

        assertThrows(IOException.class, () -> imageManager.loadImagesFromDirectory(dir));
    }

    @Test
    void testSaveImageWithNullThrowsException() {
        BufferedImage image = new BufferedImage(5, 5, BufferedImage.TYPE_INT_RGB);
        File file = tempDir.resolve("output.png").toFile();

        assertThrows(IllegalArgumentException.class, () -> imageManager.saveImage(null, file));
        assertThrows(IllegalArgumentException.class, () -> imageManager.saveImage(image, null));
    }

    @Test
    void testSaveImageSuccessfully() throws IOException {
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        File outputFile = tempDir.resolve("output.png").toFile();

        imageManager.saveImage(image, outputFile);

        assertTrue(outputFile.exists(), "Output file should exist");

        BufferedImage loadedImage = imageManager.loadImage(outputFile);
        assertNotNull(loadedImage, "Loaded image should not be null");
        assertEquals(10, loadedImage.getWidth(), "Width should match");
        assertEquals(10, loadedImage.getHeight(), "Height should match");
    }
}

