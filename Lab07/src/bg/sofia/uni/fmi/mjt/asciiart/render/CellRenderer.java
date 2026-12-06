package bg.sofia.uni.fmi.mjt.asciiart.render;

/**
 * Appends a single ASCII-art cell to the output being built.
 * Implementations decide how a cell's symbol is written (plain, colored, ...).
 */
public interface CellRenderer {

    /**
     * Appends one cell to the output.
     *
     * @param output the builder that accumulates the ASCII art
     * @param symbol the character chosen for the cell
     * @param rgb    the cell's average color, packed in the low 24 bits
     * @throws IllegalArgumentException if output is null
     */
    void appendCell(StringBuilder output, char symbol, int rgb);

    /**
     * Appends anything that must close a row (e.g. a reset escape).
     * The default implementation appends nothing.
     *
     * @param output the builder that accumulates the ASCII art
     * @throws IllegalArgumentException if output is null
     */
    default void endRow(StringBuilder output) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }
    }
}