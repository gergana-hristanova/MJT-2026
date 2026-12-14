package bg.sofia.uni.fmi.mjt.boardgames.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoardGameTest {
    private static final int[] INTEGER_COLUMNS = {0, 2, 3, 4, 5, 6, 7, 9, 11};
    private static final int[] REQUIRED_COLUMNS = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11};

    @Test
    void acceptsEmptyDomainsWhenMechanicsArePresent() {
        String[] tokens = validTokens();
        tokens[12] = "Drafting";
        tokens[13] = "";

        BoardGame game = BoardGame.of(row(tokens));

        assertEquals(Set.of("Drafting"), game.mechanics());
        assertEquals(Set.of(), game.domains());
    }

    @Test
    void acceptsEmptyMechanicsWhenDomainsArePresent() {
        String[] tokens = validTokens();
        tokens[12] = "";
        tokens[13] = "Family";

        BoardGame game = BoardGame.of(row(tokens));

        assertEquals(Set.of(), game.mechanics());
        assertEquals(Set.of("Family"), game.domains());
    }

    @Test
    void acceptsMaximumScores() {
        String[] tokens = validTokens();
        tokens[8] = "10";
        tokens[10] = "5";

        BoardGame game = BoardGame.of(row(tokens));

        assertEquals(10, game.ratingAverage());
        assertEquals(5, game.complexityAverage());
    }

    @Test
    void acceptsRowEndingWithTwoEmptyLists() {
        String[] tokens = validTokens();
        tokens[12] = "";
        tokens[13] = "";

        BoardGame game = BoardGame.of(row(tokens));

        assertEquals(Set.of(), game.mechanics());
        assertEquals(Set.of(), game.domains());
    }

    @Test
    void acceptsZeroWhereOnlyNegativeValuesAreForbidden() {
        String[] tokens = validTokens();
        tokens[2] = "0";
        tokens[3] = "0";
        tokens[4] = "0";
        tokens[5] = "0";
        tokens[6] = "0";
        tokens[7] = "0";
        tokens[11] = "0";

        BoardGame game = BoardGame.of(row(tokens));

        assertEquals(0, game.yearPublished());
        assertEquals(0, game.minPlayers());
        assertEquals(0, game.maxPlayers());
        assertEquals(0, game.playTime());
        assertEquals(0, game.minAge());
        assertEquals(0, game.usersRated());
        assertEquals(0, game.ownedUsers());
    }

    @Test
    void parsesEveryColumnAndNormalizesPaddingAndListItems() {
        String[] tokens = {
                " 31 ", " Drafting game ", " 2020 ", " 2 ", " 4 ", " 30 ", " 8 ",
                " 10 ", " 8.5 ", " 12 ", " 2.0 ", " 50 ",
                " Drafting, Drafting,, Tile Placement, , Tile Placement ",
                " Family, , Family "
        };

        BoardGame game = BoardGame.of(row(tokens));

        assertEquals(31, game.id());
        assertEquals("Drafting game", game.name());
        assertEquals(2020, game.yearPublished());
        assertEquals(2, game.minPlayers());
        assertEquals(4, game.maxPlayers());
        assertEquals(30, game.playTime());
        assertEquals(8, game.minAge());
        assertEquals(10, game.usersRated());
        assertEquals(8.5, game.ratingAverage());
        assertEquals(12, game.bggRank());
        assertEquals(2.0, game.complexityAverage());
        assertEquals(50, game.ownedUsers());
        assertEquals(Set.of("Drafting", "Tile Placement"), game.mechanics());
        assertEquals(Set.of("Family"), game.domains());
    }

    @Test
    void rejectsBlankValueInEveryRequiredColumn() {
        for (int column : REQUIRED_COLUMNS) {
            String[] tokens = validTokens();
            tokens[column] = " ";

            assertThrows(IllegalArgumentException.class, () -> BoardGame.of(row(tokens)),
                    "Column " + column + " must not be blank");
        }
    }

    @Test
    void rejectsComplexityAboveItsMaximum() {
        String[] tokens = validTokens();
        tokens[10] = "5.01";

        assertThrows(IllegalArgumentException.class, () -> BoardGame.of(row(tokens)));
    }

    @Test
    void rejectsFractionsInIntegerColumns() {
        for (int column : INTEGER_COLUMNS) {
            String[] tokens = validTokens();
            tokens[column] = "1.5";

            assertThrows(IllegalArgumentException.class, () -> BoardGame.of(row(tokens)),
                    "Column " + column + " must be an integer");
        }
    }

    @Test
    void rejectsNegativeCountsTimeAndAge() {
        int[] columns = {3, 4, 5, 6, 7, 11};
        for (int column : columns) {
            String[] tokens = validTokens();
            tokens[column] = "-1";

            assertThrows(IllegalArgumentException.class, () -> BoardGame.of(row(tokens)),
                    "Column " + column + " must not be negative");
        }
    }

    @Test
    void rejectsNegativeValueInPositiveColumns() {
        for (int column : new int[]{0, 9}) {
            String[] tokens = validTokens();
            tokens[column] = "-1";

            assertThrows(IllegalArgumentException.class, () -> BoardGame.of(row(tokens)));
        }
    }

    @Test
    void rejectsNonNumericValueInEveryNumericColumn() {
        int[] numericColumns = {0, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11};
        for (int column : numericColumns) {
            String[] tokens = validTokens();
            tokens[column] = "not-a-number";

            assertThrows(IllegalArgumentException.class, () -> BoardGame.of(row(tokens)),
                    "Column " + column + " must be numeric");
        }
    }

    @Test
    void rejectsNullEmptyAndBlankInput() {
        assertThrows(IllegalArgumentException.class, () -> BoardGame.of(null));
        assertThrows(IllegalArgumentException.class, () -> BoardGame.of(""));
        assertThrows(IllegalArgumentException.class, () -> BoardGame.of("   "));
    }

    @Test
    void rejectsNullNameInConstructor() {
        assertThrows(IllegalArgumentException.class, () -> new BoardGame(
                31, null, 2020, 2, 4, 30, 8, 10, 8.5, 12, 2.0, 50,
                Set.of("Drafting"), Set.of("Family")
        ));
    }

    @Test
    void rejectsRatingAboveItsMaximum() {
        String[] tokens = validTokens();
        tokens[8] = "10.01";

        assertThrows(IllegalArgumentException.class, () -> BoardGame.of(row(tokens)));
    }

    @Test
    void rejectsRowsWithMissingOrExtraColumns() {
        String[] valid = validTokens();
        String missingColumn = row(Arrays.copyOf(valid, valid.length - 1));
        String extraColumn = row(Arrays.copyOf(valid, valid.length + 1));

        assertThrows(IllegalArgumentException.class, () -> BoardGame.of(missingColumn));
        assertThrows(IllegalArgumentException.class, () -> BoardGame.of(extraColumn));
    }

    @Test
    void rejectsScoresBelowTheirMinimum() {
        for (int column : new int[]{8, 10}) {
            String[] tokens = validTokens();
            tokens[column] = "-0.01";

            assertThrows(IllegalArgumentException.class, () -> BoardGame.of(row(tokens)));
        }
    }

    @Test
    void rejectsZeroInPositiveColumns() {
        for (int column : new int[]{0, 9}) {
            String[] tokens = validTokens();
            tokens[column] = "0";

            assertThrows(IllegalArgumentException.class, () -> BoardGame.of(row(tokens)));
        }
    }

    private static String[] validTokens() {
        return new String[]{
                "31", "Drafting game", "2020", "2", "4", "30", "8",
                "10", "8.5", "12", "2.0", "50", "Drafting", "Family"
        };
    }

    private static String row(String[] tokens) {
        return String.join(";", tokens);
    }
}
