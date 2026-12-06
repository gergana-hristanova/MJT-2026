import bg.sofia.uni.fmi.mjt.asciiart.AsciiArtConverter;
import bg.sofia.uni.fmi.mjt.asciiart.DefaultAsciiArtConverter;
import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.brightness.LuminanceBrightness;
import bg.sofia.uni.fmi.mjt.asciiart.filesystem.FileSystemImageManager;
import bg.sofia.uni.fmi.mjt.asciiart.filesystem.LocalFileSystemImageManager;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.DensityRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.AnsiColorCellRenderer;
import bg.sofia.uni.fmi.mjt.asciiart.render.PlainCellRenderer;

import java.awt.image.BufferedImage;

private static final int OUTPUT_WIDTH = 100;
private static final String DEFAULT_IMAGE_PATH = "Lab07/src/bg/sofia/uni/fmi/mjt/asciiart/car.png";

void main(String[] args) {
    try {
        FileSystemImageManager fsImageManager = new LocalFileSystemImageManager();

        File imageFile = new File(args.length == 0 ? DEFAULT_IMAGE_PATH : args[0]);
        BufferedImage image = fsImageManager.loadImage(imageFile);

        BrightnessConverter brightness = new LuminanceBrightness();
        CharacterRamp ramp = new DensityRamp();

        AsciiArtConverter plain = new DefaultAsciiArtConverter(brightness, ramp, new PlainCellRenderer());
        String asciiArt = plain.convert(image, OUTPUT_WIDTH);
        IO.println(asciiArt);
        fsImageManager.saveAsciiArt(asciiArt, new File("car.txt"));

        AsciiArtConverter color = new DefaultAsciiArtConverter(brightness, ramp, new AnsiColorCellRenderer());
        String colored = color.convert(image, OUTPUT_WIDTH);
        fsImageManager.saveAsciiArt(colored, new File("car-color.txt"));
    } catch (Exception e) {
        IO.println("ERROR: " + e.getMessage() + "\n" + Arrays.toString(e.getStackTrace()));
    }
}