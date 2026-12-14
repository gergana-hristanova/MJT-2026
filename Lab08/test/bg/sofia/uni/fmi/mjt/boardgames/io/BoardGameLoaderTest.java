package bg.sofia.uni.fmi.mjt.boardgames.io;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BoardGameLoaderTest {
    private static final String HEADER =
            "ID;Name;Year Published;Min Players;Max Players;Play Time;Min Age;Users Rated;"
                    + "Rating Average;BGG Rank;Complexity Average;Owned Users;Mechanics;Domains";

    @Test
    void leavesSuppliedReaderOpen() throws IOException {
        TrackingReader reader = new TrackingReader(HEADER + "\n" + row(31, "Drafting game", "Drafting", "Family"));

        BoardGameLoader.load(reader);

        assertFalse(reader.closed);
    }

    @Test
    void loadsTheFirstGameImmediatelyAfterTheHeader() throws IOException {
        BoardGame expected = BoardGame.of(row(31, "Drafting game", "Drafting", "Family"));

        assertEquals(List.of(expected), BoardGameLoader.load(
                new StringReader(HEADER + "\n" + row(31, "Drafting game", "Drafting", "Family"))));
    }

    @Test
    void loadsValidRecordsInSourceOrderAcrossBlankAndInvalidLines() throws IOException {
        BoardGame first = BoardGame.of(row(31, "Drafting game", "Drafting", "Family"));
        BoardGame second = BoardGame.of(row(7, "Solo game", "", ""));
        String input = HEADER + "\n"
                + row(31, "Drafting game", "Drafting", "Family") + "\n"
                + "\n"
                + "malformed row\n"
                + row(7, "Solo game", "", "");

        assertEquals(List.of(first, second), BoardGameLoader.load(new StringReader(input)));
    }

    @Test
    void propagatesReadFailureAfterAValidRecord() {
        String firstGame = row(31, "Drafting game", "Drafting", "Family") + "\n";
        String input = HEADER + "\n" + firstGame + row(7, "Solo game", "", "");
        Reader reader = new FailingReader(input, (HEADER + "\n" + firstGame).length());

        assertThrows(IOException.class, () -> BoardGameLoader.load(reader));
    }

    @Test
    void rejectsNullReader() {
        assertThrows(IllegalArgumentException.class, () -> BoardGameLoader.load(null));
    }

    @Test
    void returnsEmptyListWhenThereAreNoValidRecords() throws IOException {
        String input = HEADER + "\n\nnot a game\n";

        assertEquals(List.of(), BoardGameLoader.load(new StringReader(input)));
    }

    private static String row(int id, String name, String mechanics, String domains) {
        return id + ";" + name + ";2020;1;4;30;8;10;8.5;" + id + ";2.0;50;"
                + mechanics + ";" + domains;
    }

    private static class TrackingReader extends StringReader {
        private boolean closed;

        TrackingReader(String value) {
            super(value);
        }

        @Override
        public void close() {
            closed = true;
            super.close();
        }
    }

    private static class FailingReader extends Reader {
        private final String content;
        private final int failAfter;
        private int position;

        FailingReader(String content, int failAfter) {
            this.content = content;
            this.failAfter = failAfter;
        }

        @Override
        public int read(char[] buffer, int offset, int length) throws IOException {
            if (position >= failAfter) {
                throw new IOException("Synthetic read failure");
            }

            int count = Math.min(length, Math.min(failAfter - position, content.length() - position));
            content.getChars(position, position + count, buffer, offset);
            position += count;
            return count;
        }

        @Override
        public void close() {
        }
    }
}
