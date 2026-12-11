package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LocalFileSystemImageManagerTest {
    @TempDir
    Path tempDir;

    private final LocalFileSystemImageManager manager = new LocalFileSystemImageManager();

    @Test
    public void testLoadImagePng() throws IOException {
        Path imagePath = writeImage("sample.png", "png");

        BufferedImage image = manager.loadImage(imagePath.toFile());

        assertEquals(2, image.getWidth());
        assertEquals(3, image.getHeight());
    }

    @Test
    public void testLoadImageRejectsNullMissingDirectoryAndUnsupportedFiles() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> manager.loadImage(null));
        assertThrows(IOException.class, () -> manager.loadImage(tempDir.resolve("missing.png").toFile()));
        assertThrows(IOException.class, () -> manager.loadImage(tempDir.toFile()));

        Path unsupported = Files.writeString(tempDir.resolve("sample.gif"), "not an image");
        assertThrows(IOException.class, () -> manager.loadImage(unsupported.toFile()));
    }

    @Test
    public void testLoadImagesFromDirectoryLoadsSupportedFilesOnly() throws IOException {
        writeImage("first.png", "png");
        writeImage("second.bmp", "bmp");
        Files.writeString(tempDir.resolve("notes.txt"), "ignored");

        List<BufferedImage> images = manager.loadImagesFromDirectory(tempDir.toFile());

        assertEquals(2, images.size());
    }

    @Test
    public void testLoadImagesFromDirectoryRejectsInvalidDirectory() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> manager.loadImagesFromDirectory(null));
        assertThrows(IOException.class,
                () -> manager.loadImagesFromDirectory(tempDir.resolve("missing").toFile()));

        Path file = writeImage("image.png", "png");
        assertThrows(IOException.class, () -> manager.loadImagesFromDirectory(file.toFile()));
    }

    @Test
    public void testSaveAsciiArtWritesContentAndRejectsExistingFile() throws IOException {
        File output = tempDir.resolve("art.txt").toFile();

        manager.saveAsciiArt("##\n..", output);

        assertEquals("##\n..", Files.readString(output.toPath()));
        assertThrows(IOException.class, () -> manager.saveAsciiArt("again", output));
    }

    @Test
    public void testSaveAsciiArtRejectsNullAndMissingParent() {
        assertThrows(IllegalArgumentException.class, () -> manager.saveAsciiArt(null, new File("art.txt")));
        assertThrows(IllegalArgumentException.class, () -> manager.saveAsciiArt("art", null));
        assertThrows(IOException.class,
                () -> manager.saveAsciiArt("art", tempDir.resolve("missing/art.txt").toFile()));
    }

    private Path writeImage(String name, String format) throws IOException {
        BufferedImage image = new BufferedImage(2, 3, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, 0x123456);
        Path path = tempDir.resolve(name);
        assertTrue(ImageIO.write(image, format, path.toFile()));
        return path;
    }
}
