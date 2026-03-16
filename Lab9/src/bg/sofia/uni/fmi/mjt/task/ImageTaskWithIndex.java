package bg.sofia.uni.fmi.mjt.task;

import java.awt.image.BufferedImage;

public record ImageTaskWithIndex(BufferedImage coverImage, BufferedImage secretImage, String filename) {
}
