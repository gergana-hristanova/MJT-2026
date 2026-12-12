package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public interface BoardGameAnalyzer {

    /**
     * Returns an unmodifiable list of all loaded board games,
     * preserving their original order.
     *
     * @return an unmodifiable list of all board games
     */
    List<BoardGame> allGames();

    /**
     * Returns an unmodifiable set of all unique mechanics
     * present in the dataset.
     *
     * @return an unmodifiable set of unique board game mechanics
     */
    Set<String> allMechanics();

    /**
     * Returns all games suitable for a group of players.
     * <p>
     * A game is suitable if:
     * - the player count is between its minimum and maximum
     * number of players, inclusive;
     * - its play time does not exceed maxPlayTime;
     * - its minimum age does not exceed youngestPlayerAge.
     * <p>
     * The result is sorted by BGG rank (best-ranked first),
     * then by ID in ascending order in case of a tie.
     *
     * @param playerCount       the number of players
     * @param maxPlayTime       the available time in minutes
     * @param youngestPlayerAge the age of the youngest player
     * @return a list of suitable board games
     * @throws IllegalArgumentException if playerCount or
     *                                  maxPlayTime is non-positive, or if
     *                                  youngestPlayerAge is negative
     */
    List<BoardGame> findSuitableGames(
            int playerCount,
            int maxPlayTime,
            int youngestPlayerAge
    );

    /**
     * Returns the top N games by number of owned users,
     * in descending order.
     * <p>
     * In case of a tie, prefer the game with the better
     * BGG rank, then the game with the smaller ID.
     * <p>
     * If n exceeds the number of games in the dataset,
     * returns all games in the specified order.
     *
     * @param n the maximum number of games to return
     * @return a list of the N most owned board games
     * @throws IllegalArgumentException if n is negative
     */
    List<BoardGame> topNMostOwnedGames(int n);

    /**
     * Calculates the average game rating for each domain
     * present in the dataset.
     * <p>
     * A game belonging to multiple domains contributes
     * its rating to each of them.
     * <p>
     * All games have equal weight, regardless of the
     * number of users who rated them.
     *
     * @return a map from domain to average game rating
     */
    Map<String, Double> averageRatingByDomain();

    /**
     * Determines the highest-rated game for each
     * publication year present in the dataset.
     * <p>
     * In case of equal ratings, prefer the game with
     * more users who have rated it.
     * <p>
     * If there is still a tie, prefer the game
     * with the smaller ID.
     *
     * @return a map from publication year to board game
     */
    Map<Integer, BoardGame> highestRatedGameByYear();

    /**
     * Calculates the frequency of each mechanic
     * within each domain.
     * <p>
     * Frequency is defined as the number of games
     * belonging to the domain that contain the mechanic.
     * <p>
     * A game belonging to multiple domains contributes
     * to the mechanic frequencies of each of them.
     * <p>
     * Domains whose games contain no mechanics are
     * mapped to an empty map.
     *
     * @return a map from domain to a nested map
     * of mechanic frequencies
     */
    Map<String, Map<String, Long>> mechanicFrequencyByDomain();

    /**
     * Returns all games matching the supplied predicate,
     * sorted according to the supplied comparator.
     * <p>
     * Games considered equal by the comparator preserve
     * their original relative order in the dataset.
     *
     * @param filter     the predicate used to filter games
     * @param comparator the comparator used to sort games
     * @return a sorted list of matching board games
     * @throws IllegalArgumentException if filter or
     *                                  comparator is null
     */
    List<BoardGame> findGames(
            Predicate<BoardGame> filter,
            Comparator<BoardGame> comparator
    );

    /**
     * Returns up to N games most similar to the game
     * with the specified ID, based on their mechanics.
     * <p>
     * Similarity is calculated using the Jaccard index.
     * <p>
     * The reference game itself and games with zero
     * similarity are excluded from the result.
     * <p>
     * Results are ordered by similarity in descending order.
     * <p>
     * In case of a tie, prefer the game with the better
     * BGG rank, then the game with the smaller ID.
     *
     * @param gameId the ID of the reference game
     * @param n      the maximum number of recommendations
     * @return a list of similar board games
     * @throws IllegalArgumentException if n is negative
     *                                  or no game with the specified ID exists
     */
    List<BoardGame> recommendSimilarGames(int gameId, int n);
}