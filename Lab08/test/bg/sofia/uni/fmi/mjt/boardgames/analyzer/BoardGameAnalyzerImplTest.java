package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardGameAnalyzerImplTest {
    @Test
    void acceptsYoungestPlayerAgedZero() {
        BoardGame ageZero = suitabilityGame(1, 1, 1, 2, 30, 0);
        BoardGame older = suitabilityGame(2, 2, 1, 2, 30, 1);
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of(ageZero, older));

        assertEquals(List.of(ageZero), analyzer.findSuitableGames(1, 30, 0));
    }

    @Test
    void allGamesPreservesInputOrderAndIsUnmodifiable() {
        BoardGame first = game(3);
        BoardGame second = game(1);
        BoardGame third = game(2);
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(new ArrayList<>(List.of(first, second, third)));
        List<BoardGame> result = analyzer.allGames();

        assertEquals(List.of(first, second, third), result);
        assertThrows(UnsupportedOperationException.class, () -> result.add(game(4)));
    }

    @Test
    void allMechanicsIncludesGamesWithoutDomainsAndIsUnmodifiable() {
        BoardGame first = game(1, Set.of("Drafting"), Set.of());
        BoardGame second = game(2, Set.of("Worker Placement"), Set.of("Strategy"));
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of(first, second));
        Set<String> result = analyzer.allMechanics();

        assertEquals(Set.of("Drafting", "Worker Placement"), result);
        assertThrows(UnsupportedOperationException.class, () -> result.add("Deck Building"));
    }

    @Test
    void domainAveragesGiveEachGameEqualWeightInEachOfItsDomains() {
        BoardGame lightlyRated = game(1, 1, 1, 8.0, 2020, 1, Set.of(), Set.of("Strategy"));
        BoardGame heavilyRated = game(2, 2, 1000, 6.0, 2021, 1000, Set.of(), Set.of("Strategy", "Family"));
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of(lightlyRated, heavilyRated));

        assertEquals(Map.of("Strategy", 7.0, "Family", 6.0), analyzer.averageRatingByDomain());
    }

    @Test
    void emptyDatasetProducesEmptyCollections() {
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of());

        assertTrue(analyzer.allGames().isEmpty());
        assertTrue(analyzer.allMechanics().isEmpty());
        assertTrue(analyzer.findSuitableGames(1, 1, 0).isEmpty());
        assertTrue(analyzer.topNMostOwnedGames(0).isEmpty());
        assertTrue(analyzer.averageRatingByDomain().isEmpty());
        assertTrue(analyzer.highestRatedGameByYear().isEmpty());
        assertTrue(analyzer.mechanicFrequencyByDomain().isEmpty());
        assertTrue(analyzer.findGames(game -> true, Comparator.comparingInt(BoardGame::id)).isEmpty());
    }

    @Test
    void findGamesRejectsEitherNullArgument() {
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of(game(1)));

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findGames(null, Comparator.comparingInt(BoardGame::id)));
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findGames(boardGame -> true, null));
    }

    @Test
    void findGamesUsesSuppliedPredicateAndStableComparatorOrder() {
        BoardGame first = game(3, 1, 20, 7.0, 2020, 5, Set.of(), Set.of());
        BoardGame filtered = game(2, 1, 20, 7.0, 2020, 5, Set.of(), Set.of());
        BoardGame second = game(1, 1, 20, 7.0, 2020, 5, Set.of(), Set.of());
        BoardGame last = game(4, 2, 20, 7.0, 2020, 5, Set.of(), Set.of());
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of(first, filtered, second, last));

        List<BoardGame> result = analyzer.findGames(
                boardGame -> boardGame.id() != 2,
                Comparator.comparingInt(BoardGame::bggRank)
        );

        assertEquals(List.of(first, second, last), result);
    }

    @Test
    void highestRatedBreaksTiesByVotesThenSmallerIdForEachYear() {
        BoardGame fewerVotes = game(5, 1, 0, 8.0, 2020, 99, Set.of(), Set.of());
        BoardGame largerId = game(9, 2, 0, 8.0, 2020, 100, Set.of(), Set.of());
        BoardGame smallerId = game(3, 3, 0, 8.0, 2020, 100, Set.of(), Set.of());
        BoardGame nextYear = game(7, 4, 0, 9.0, 2021, 1, Set.of(), Set.of());
        BoardGameAnalyzer analyzer =
                new BoardGameAnalyzerImpl(List.of(fewerVotes, largerId, smallerId, nextYear));

        assertEquals(Map.of(2020, smallerId, 2021, nextYear), analyzer.highestRatedGameByYear());
    }

    @Test
    void mechanicFrequenciesCountGamesPerDomainAndKeepDomainsWithoutMechanics() {
        BoardGame first = game(1, Set.of("Drafting", "Set Collection"), Set.of("Strategy", "Family"));
        BoardGame second = game(2, Set.of("Drafting"), Set.of("Strategy"));
        BoardGame third = game(3, Set.of(), Set.of("Abstract"));
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of(first, second, third));

        assertEquals(Map.of(
                "Strategy", Map.of("Drafting", 2L, "Set Collection", 1L),
                "Family", Map.of("Drafting", 1L, "Set Collection", 1L),
                "Abstract", Map.of()
        ), analyzer.mechanicFrequencyByDomain());
    }

    @Test
    void mostOwnedHandlesZeroAndNegativeLimits() {
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of(game(1)));

        assertTrue(analyzer.topNMostOwnedGames(0).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> analyzer.topNMostOwnedGames(-1));
    }

    @Test
    void mostOwnedOrdersByOwnersThenRankThenIdBeforeLimiting() {
        BoardGame id1 = game(1, 3, 100, 7.0, 2020, 10, Set.of(), Set.of());
        BoardGame id2 = game(2, 5, 100, 7.0, 2020, 10, Set.of(), Set.of());
        BoardGame id3 = game(3, 4, 100, 7.0, 2020, 10, Set.of(), Set.of());
        BoardGame id4 = game(4, 4, 100, 7.0, 2020, 10, Set.of(), Set.of());
        BoardGame id5 = game(5, 1, 50, 7.0, 2020, 10, Set.of(), Set.of());
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of(id2, id5, id4, id1, id3));

        assertEquals(List.of(id1, id3, id4, id2), analyzer.topNMostOwnedGames(4));
    }

    @Test
    void rejectsInvalidGroupSizeTimeOrAge() {
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of());

        assertThrows(IllegalArgumentException.class, () -> analyzer.findSuitableGames(0, 30, 8));
        assertThrows(IllegalArgumentException.class, () -> analyzer.findSuitableGames(2, 0, 8));
        assertThrows(IllegalArgumentException.class, () -> analyzer.findSuitableGames(2, 30, -1));
    }

    @Test
    void suitableGamesUsesInclusiveLimitsAndSortsByRankThenId() {
        BoardGame id10 = suitabilityGame(10, 5, 2, 4, 60, 0);
        BoardGame id9 = suitabilityGame(9, 5, 1, 3, 30, 0);
        BoardGame tooSlow = suitabilityGame(8, 1, 2, 2, 61, 0);
        BoardGame tooFewPlayers = suitabilityGame(7, 2, 3, 3, 30, 0);
        BoardGame tooOld = suitabilityGame(6, 3, 1, 4, 30, 1);
        BoardGameAnalyzer analyzer =
                new BoardGameAnalyzerImpl(List.of(id10, id9, tooSlow, tooFewPlayers, tooOld));

        assertEquals(List.of(id9, id10), analyzer.findSuitableGames(2, 60, 0));
    }

    @Test
    void emptyReferenceHasNoRecommendationsEvenWhenAnotherGameHasNoMechanics() {
        BoardGame reference = game(1, Set.of(), Set.of());
        BoardGame noMechanics = game(2, Set.of(), Set.of());
        BoardGame other = game(3, Set.of("Drafting"), Set.of());
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of(reference, noMechanics, other));

        assertTrue(analyzer.recommendSimilarGames(1, 5).isEmpty());
    }

    @Test
    void equalSimilarityUsesBetterRankThenSmallerId() {
        BoardGame reference = game(1, Set.of("A", "B"), Set.of());
        BoardGame worseRank = game(2, 2, 10, 7.0, 2020, 1, Set.of("A"), Set.of());
        BoardGame smallerIdSameRank = game(3, 1, 10, 7.0, 2020, 1, Set.of("A"), Set.of());
        BoardGame largerIdSameRank = game(4, 1, 10, 7.0, 2020, 1, Set.of("B"), Set.of());
        BoardGameAnalyzer analyzer =
                new BoardGameAnalyzerImpl(List.of(reference, worseRank, largerIdSameRank, smallerIdSameRank));

        assertEquals(List.of(smallerIdSameRank, largerIdSameRank, worseRank),
                analyzer.recommendSimilarGames(1, 3));
    }

    @Test
    void handlesZeroAndNegativeRecommendationLimits() {
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of(game(1)));

        assertTrue(analyzer.recommendSimilarGames(1, 0).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> analyzer.recommendSimilarGames(1, -1));
    }

    @Test
    void rejectsUnknownReferenceEvenWhenLimitIsZero() {
        BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(List.of(game(1)));

        assertThrows(IllegalArgumentException.class, () -> analyzer.recommendSimilarGames(99, 0));
    }

    @Test
    void sortsByJaccardIndexAndOmitsReferenceAndZeroSimilarity() {
        BoardGame reference = game(1, Set.of("A", "B"), Set.of());
        BoardGame exact = game(2, Set.of("A", "B"), Set.of());
        BoardGame half = game(3, Set.of("A"), Set.of());
        BoardGame lower = game(4, Set.of("A", "C"), Set.of());
        BoardGame disjoint = game(5, Set.of("C"), Set.of());
        BoardGameAnalyzer analyzer =
                new BoardGameAnalyzerImpl(List.of(reference, disjoint, lower, half, exact));

        assertEquals(List.of(exact, half, lower), analyzer.recommendSimilarGames(1, 10));
    }

    private static BoardGame game(int id) {
        return game(id, 1, 10, 7.0, 2020, 10, Set.of(), Set.of());
    }

    private static BoardGame game(int id, Set<String> mechanics, Set<String> domains) {
        return game(id, 1, 10, 7.0, 2020, 10, mechanics, domains);
    }

    private static BoardGame game(
            int id,
            int rank,
            int owned,
            double rating,
            int year,
            int usersRated,
            Set<String> mechanics,
            Set<String> domains
    ) {
        return new BoardGame(id, "Game " + id, year, 1, 4, 60, 8, usersRated,
                rating, rank, 2.0, owned, mechanics, domains);
    }

    private static BoardGame suitabilityGame(
            int id,
            int rank,
            int minPlayers,
            int maxPlayers,
            int playTime,
            int minAge
    ) {
        return new BoardGame(id, "Game " + id, 2020, minPlayers, maxPlayers, playTime,
                minAge, 10, 7.0, rank, 2.0, 10, Set.of(), Set.of());
    }
}
