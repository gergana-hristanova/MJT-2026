package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LocalFileSystemImageManager implements FileSystemImageManager {
    private static final List<String> SUPPORTED_IMAGE_FORMATS = List.of("png", "jpg", "jpeg", "bmp");

    @Override
    public BufferedImage loadImage(File imageFile) throws IOException {
        validateImageFile(imageFile);

        try (BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(imageFile))) {
            BufferedImage image = ImageIO.read(inputStream);
            if (image == null) {
                throw new IOException("Failed to decode image file: " + imageFile.getName());
            }
            return image;
        }
    }

    @Override
    public List<BufferedImage> loadImagesFromDirectory(File imagesDirectory) throws IOException {
        if (imagesDirectory == null) {
            throw new IllegalArgumentException("Images directory cannot be null");
        }

        if (!imagesDirectory.exists() || !imagesDirectory.isDirectory()) {
            throw new IOException("Path must be an existing directory");
        }

        List<BufferedImage> images = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(imagesDirectory.toPath())) {
            for (Path entry : stream) {
                if (Files.isRegularFile(entry) && isSupportedFormat(entry.getFileName().toString())) {
                    BufferedImage image = loadImage(entry.toFile());
                    images.add(image);
                }
            }
        }

        return images;
    }

    @Override
    public void saveAsciiArt(String asciiArt, File textFile) throws IOException {
        if (asciiArt == null) {
            throw new IllegalArgumentException("ASCII art string cannot be null");
        }

        if (textFile == null) {
            throw new IllegalArgumentException("Text file cannot be null");
        }

        Path filePath = textFile.toPath();
        Path parent = filePath.getParent();

        if (parent != null && !Files.exists(parent)) {
            throw new IOException("Parent directory does not exist: " + parent);
        }

        Files.writeString(filePath, asciiArt, StandardOpenOption.CREATE_NEW);
    }

    private void validateImageFile(File imageFile) throws IOException {
        if (imageFile == null) {
            throw new IllegalArgumentException("Image file cannot be null");
        }

        if (!imageFile.exists() || !imageFile.isFile()) {
            throw new IOException("Image file does not exist or is not a regular file: " + imageFile);
        }

        if (!isSupportedFormat(imageFile.getName())) {
            throw new IOException("Unsupported image format: " + imageFile.getName()
                    + ". Must be JPEG, PNG, or BMP");
        }
    }

    private boolean isSupportedFormat(String fileName) {
        String lowerName = fileName.toLowerCase(Locale.ROOT);
        for (String format : SUPPORTED_IMAGE_FORMATS) {
            if (lowerName.endsWith("." + format)) {
                return true;
            }
        }
        return false;
    }
}