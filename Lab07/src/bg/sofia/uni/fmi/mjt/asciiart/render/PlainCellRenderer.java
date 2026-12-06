package bg.sofia.uni.fmi.mjt.asciiart.render;

public class PlainCellRenderer implements CellRenderer {
    public PlainCellRenderer() {
    }

    @Override
    public void appendCell(StringBuilder output, char symbol, int rgb) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }

        output.append(symbol);
    }

    @Override
    public void endRow(StringBuilder output) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }
    }
}
