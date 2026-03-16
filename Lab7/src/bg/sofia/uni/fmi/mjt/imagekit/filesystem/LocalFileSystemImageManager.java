package bg.sofia.uni.fmi.mjt.imagekit.filesystem;

import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public class LocalFileSystemImageManager implements FileSystemImageManager {
    private static final int INDEX_NOT_FOUND = -1;

    public LocalFileSystemImageManager() {
    }

    @Override
    public BufferedImage loadImage(File imageFile) throws IOException {
        if (imageFile == null) {
            throw new IllegalArgumentException("The file cannot be null.");
        }
        if (!imageFile.exists() || !imageFile.isFile()) {
            throw new IOException("The file does not exist or is not a regular file.");
        }
        if (!isSupportedFormat(imageFile)) {
            throw new IOException("The file is not in a supported format.");
        }
        try (FileInputStream fileInput = new FileInputStream(imageFile);
                BufferedInputStream bufferedInput = new BufferedInputStream(fileInput)) {
            return ImageIO.read(bufferedInput);
        }
    }

    @Override
    public List<BufferedImage> loadImagesFromDirectory(File imagesDirectory) throws IOException {
        if (imagesDirectory == null) {
            throw new IllegalArgumentException("The directory cannot be null.");
        }
        if (!imagesDirectory.exists() || !imagesDirectory.isDirectory()) {
            throw new IOException("The directory does not exist or is not a directory.");
        }
        List<BufferedImage> images = new ArrayList<>();
        File[] files = imagesDirectory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    if (!isSupportedFormat(file)) {
                        throw new IOException(
                            "The file " + file.getName() + " is not in a supported format.");
                    }
                    images.add(loadImage(file));
                }
            }
        }
        return images;
    }

    @Override
    public void saveImage(BufferedImage image, File imageFile) throws IOException {
        if (image == null || imageFile == null) {
            throw new IllegalArgumentException("The image and the file cannot be null.");
        }
        if (imageFile.exists()) {
            throw new IOException("The file already exists.");
        }
        File parentDir = imageFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            throw new IOException("The parent directory does not exist.");
        }
        if (!isSupportedFormat(imageFile)) {
            throw new IOException("The file is not in a supported format.");
        }
        int index = imageFile.getName().lastIndexOf(".");
        if (index == INDEX_NOT_FOUND) {
            throw new IOException("The file must have an extension.");
        }
        String extension = imageFile.getName().substring(index + 1).toLowerCase();
        try (FileOutputStream fileInput = new FileOutputStream(imageFile);
                BufferedOutputStream bufferedInput = new BufferedOutputStream(fileInput)) {
            ImageIO.write(image, extension, bufferedInput);
        }
    }

    private boolean isSupportedFormat(File file) {
        String fileName = file.getName().toLowerCase();
        return fileName.endsWith(".jpg") || fileName.endsWith(".png") || fileName.endsWith(".bmp");
    }
}
