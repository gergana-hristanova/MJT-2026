package bg.sofia.uni.fmi.mjt.asciiart.render;

public class AnsiColorCellRenderer implements CellRenderer {
    private static final int R_BIT_OFFSET = 16;
    private static final int G_BIT_OFFSET = 8;
    private static final int B_BIT_OFFSET = 0;

    private static final int BIT_MASK = 0x000000FF;

    @Override
    public void appendCell(StringBuilder output, char symbol, int rgb) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }

        int r = (rgb >> R_BIT_OFFSET) & BIT_MASK;
        int g = (rgb >> G_BIT_OFFSET) & BIT_MASK;
        int b = (rgb >> B_BIT_OFFSET) & BIT_MASK;

        output.append(String.format("\u001B[38;2;%d;%d;%dm%c", r, g, b, symbol));
    }

    @Override
    public void endRow(StringBuilder output) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }

        output.append("\u001B[0m");
    }
}
