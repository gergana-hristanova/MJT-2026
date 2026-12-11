package bg.sofia.uni.fmi.mjt.asciiart.render;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CellRendererTest {
    @Test
    public void testPlainRendererAppendsOnlySymbol() {
        StringBuilder output = new StringBuilder("before");

        new PlainCellRenderer().appendCell(output, '#', 0x123456);
        new PlainCellRenderer().endRow(output);

        assertEquals("before#", output.toString());
    }

    @Test
    public void testPlainRendererRejectsNullOutput() {
        PlainCellRenderer renderer = new PlainCellRenderer();

        assertThrows(IllegalArgumentException.class, () -> renderer.appendCell(null, '#', 0));
        assertThrows(IllegalArgumentException.class, () -> renderer.endRow(null));
    }

    @Test
    public void testAnsiRendererAppendsTruecolorCellAndReset() {
        StringBuilder output = new StringBuilder();
        AnsiColorCellRenderer renderer = new AnsiColorCellRenderer();

        renderer.appendCell(output, '#', 0x123456);
        renderer.endRow(output);

        assertEquals("\u001B[38;2;18;52;86m#\u001B[0m", output.toString());
    }

    @Test
    public void testAnsiRendererRejectsNullOutput() {
        AnsiColorCellRenderer renderer = new AnsiColorCellRenderer();

        assertThrows(IllegalArgumentException.class, () -> renderer.appendCell(null, '#', 0));
        assertThrows(IllegalArgumentException.class, () -> renderer.endRow(null));
    }
}
