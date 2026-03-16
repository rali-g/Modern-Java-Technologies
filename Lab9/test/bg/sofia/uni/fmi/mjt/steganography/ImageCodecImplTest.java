package bg.sofia.uni.fmi.mjt.steganography;

import bg.sofia.uni.fmi.mjt.image.ImageHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ImageCodecImplTest {

    @TempDir
    Path tempDir;

    private ImageCodecImpl imageCodec;
    private Path coverDir;
    private Path secretDir;
    private Path outputDir;
    private Path extractDir;

    @BeforeEach
    void setUp() throws IOException {
        imageCodec = new ImageCodecImpl();
        coverDir = tempDir.resolve("cover");
        secretDir = tempDir.resolve("secret");
        outputDir = tempDir.resolve("output");
        extractDir = tempDir.resolve("extract");

        Files.createDirectories(coverDir);
        Files.createDirectories(secretDir);
        Files.createDirectories(outputDir);
        Files.createDirectories(extractDir);
    }

    @Test
    void testEmbedPNGImagesWithValidImages() throws IOException {
        BufferedImage coverImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        BufferedImage secretImage = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);

        File coverFile = coverDir.resolve("cover1.png").toFile();
        File secretFile = secretDir.resolve("secret1.png").toFile();

        ImageIO.write(coverImage, "png", coverFile);
        ImageIO.write(secretImage, "png", secretFile);

        imageCodec.embedPNGImages(coverDir.toString(), secretDir.toString(), outputDir.toString());

        File outputFile = outputDir.resolve("cover1.png").toFile();
        assertTrue(outputFile.exists(), "Output file should exist");
        assertTrue(outputFile.length() > 0, "Output file should not be empty");
    }

    @Test
    void testEmbedPNGImagesWithMultipleImages() throws IOException {
        for (int i = 1; i <= 3; i++) {
            BufferedImage coverImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
            BufferedImage secretImage = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);

            File coverFile = coverDir.resolve("cover" + i + ".png").toFile();
            File secretFile = secretDir.resolve("secret" + i + ".png").toFile();

            ImageIO.write(coverImage, "png", coverFile);
            ImageIO.write(secretImage, "png", secretFile);
        }

        imageCodec.embedPNGImages(coverDir.toString(), secretDir.toString(), outputDir.toString());

        for (int i = 1; i <= 3; i++) {
            File outputFile = outputDir.resolve("cover" + i + ".png").toFile();
            assertTrue(outputFile.exists(), "Output file cover" + i + ".png should exist");
        }
    }

    @Test
    void testEmbedPNGImagesWithEmptyDirectory() {
        imageCodec.embedPNGImages(coverDir.toString(), secretDir.toString(), outputDir.toString());

        File[] outputFiles = outputDir.toFile().listFiles();
        assertNotNull(outputFiles);
        assertEquals(0, outputFiles.length, "No output files should be created for empty directories");
    }

    @Test
    void testEmbedPNGImagesIgnoresNonPNGFiles() throws IOException {
        BufferedImage coverImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        BufferedImage secretImage = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);

        File coverFile = coverDir.resolve("cover1.png").toFile();
        File secretFile = secretDir.resolve("secret1.png").toFile();
        File nonPngFile = coverDir.resolve("image.jpg").toFile();

        ImageIO.write(coverImage, "png", coverFile);
        ImageIO.write(secretImage, "png", secretFile);
        Files.writeString(nonPngFile.toPath(), "not a png");

        imageCodec.embedPNGImages(coverDir.toString(), secretDir.toString(), outputDir.toString());

        File[] outputFiles = outputDir.toFile().listFiles();
        assertNotNull(outputFiles);
        assertEquals(1, outputFiles.length, "Only PNG files should be processed");
    }

    @Test
    void testEmbedPNGImagesWithLexicographicOrdering() throws IOException {
        String[] coverNames = {"cover_c.png", "cover_a.png", "cover_b.png"};
        String[] secretNames = {"secret_c.png", "secret_a.png", "secret_b.png"};

        for (String name : coverNames) {
            BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
            ImageIO.write(image, "png", coverDir.resolve(name).toFile());
        }

        for (String name : secretNames) {
            BufferedImage image = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);
            ImageIO.write(image, "png", secretDir.resolve(name).toFile());
        }

        imageCodec.embedPNGImages(coverDir.toString(), secretDir.toString(), outputDir.toString());

        File[] outputFiles = outputDir.toFile().listFiles();
        assertNotNull(outputFiles);
        assertEquals(3, outputFiles.length, "Three output files should be created");
    }

    @Test
    void testExtractPNGImagesWithEmptyDirectory() {
        imageCodec.extractPNGImages(coverDir.toString(), extractDir.toString());

        File[] outputFiles = extractDir.toFile().listFiles();
        assertNotNull(outputFiles);
        assertEquals(0, outputFiles.length, "No output files should be created for empty directory");
    }


    @Test
    void testImageCodecImplWithCustomImageHandler() {
        ImageHandler customHandler = new ImageHandler();
        ImageCodecImpl codec = new ImageCodecImpl(customHandler);
        assertNotNull(codec, "Codec should be created with custom ImageHandler");
    }

    @Test
    void testImageCodecImplDefaultConstructor() {
        ImageCodecImpl codec = new ImageCodecImpl();
        assertNotNull(codec, "Codec should be created with default constructor");
    }


    @Test
    void testEmbedPNGImagesWithNonExistentDirectory() {
        Path nonExistentDir = tempDir.resolve("nonexistent");

        assertDoesNotThrow(() ->
            imageCodec.embedPNGImages(nonExistentDir.toString(), secretDir.toString(), outputDir.toString()),
            "Should handle non-existent directory gracefully");
    }

    @Test
    void testExtractPNGImagesWithNonExistentDirectory() {
        Path nonExistentDir = tempDir.resolve("nonexistent");

        assertDoesNotThrow(() ->
            imageCodec.extractPNGImages(nonExistentDir.toString(), extractDir.toString()),
            "Should handle non-existent directory gracefully");
    }
}