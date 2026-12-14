package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class BoardGameAnalyzerImpl implements BoardGameAnalyzer {
    private final List<BoardGame> boardGames;

    public BoardGameAnalyzerImpl(List<BoardGame> games) {
        boardGames = games;
    }

    @Override
    public List<BoardGame> allGames() {
        return List.copyOf(boardGames);
    }

    @Override
    public Set<String> allMechanics() {
        return boardGames.stream()
                .map(BoardGame::mechanics)
                .flatMap(Set::stream)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public List<BoardGame> findSuitableGames(int playerCount, int maxPlayTime, int youngestPlayerAge) {
        if (playerCount <= 0) {
            throw new IllegalArgumentException("Player count must be positive");
        }

        if (maxPlayTime <= 0) {
            throw new IllegalArgumentException("Max play time must be positive");
        }

        if (youngestPlayerAge < 0) {
            throw new IllegalArgumentException("Youngest play time must be zero or positive");
        }

        return boardGames.stream()
                .filter(game ->
                        game.minPlayers() <= playerCount && playerCount <= game.maxPlayers())
                .filter(game -> game.playTime() <= maxPlayTime)
                .filter(game -> game.minAge() <= youngestPlayerAge)
                .sorted(Comparator.comparingInt(BoardGame::bggRank)
                        .thenComparingInt(BoardGame::id))
                .collect(Collectors.toList());
    }

    @Override
    public List<BoardGame> topNMostOwnedGames(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("N cannot be negative");
        }

        int limit = Math.min(n, boardGames.size());

        return boardGames.stream()
                .sorted(Comparator.comparingInt(BoardGame::ownedUsers).reversed()
                        .thenComparingInt(BoardGame::bggRank)
                        .thenComparingInt(BoardGame::id))
                .limit(limit)
                .toList();
    }

    @Override
    public Map<String, Double> averageRatingByDomain() {
        return boardGames.stream()
                .flatMap(game -> game.domains().stream()
                        .map(domain -> Map.entry(domain, game.ratingAverage())))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.averagingDouble(Map.Entry::getValue)
                ));
    }

    @Override
    public Map<Integer, BoardGame> highestRatedGameByYear() {
        Comparator<BoardGame> highestRatedGameComparator =
                Comparator.comparingDouble(BoardGame::ratingAverage)
                        .thenComparingInt(BoardGame::usersRated)
                        .thenComparing(BoardGame::id, Comparator.reverseOrder());

        return boardGames.stream()
                .collect(Collectors.toMap(
                        BoardGame::yearPublished,
                        Function.identity(),
                        BinaryOperator.maxBy(highestRatedGameComparator)
                ));
    }

    @Override
    public Map<String, Map<String, Long>> mechanicFrequencyByDomain() {
        return boardGames.stream()
                .flatMap(game -> game.domains().stream()
                        .map(domain -> Map.entry(domain, game.mechanics())))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.flatMapping(
                                entry -> entry.getValue().stream(),
                                Collectors.groupingBy(
                                        mechanic -> mechanic,
                                        Collectors.counting()
                                )
                        )
                ));
    }

    @Override
    public List<BoardGame> findGames(Predicate<BoardGame> filter, Comparator<BoardGame> comparator) {
        if (filter == null) {
            throw new IllegalArgumentException("Predicate filter cannot be null");
        }

        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }

        return boardGames.stream()
                .filter(filter)
                .sorted(comparator)
                .toList();
    }

    @Override
    public List<BoardGame> recommendSimilarGames(int gameId, int n) {
        if (n < 0) {
            throw new IllegalArgumentException("N cannot be negative");
        }

        final BoardGame targetGame;
        try {
            targetGame = boardGames.stream()
                    .filter(game -> game.id() == gameId)
                    .toList()
                    .getFirst();
        } catch (NoSuchElementException e) {
            throw new IllegalArgumentException("Game with id " + gameId + " + does not exist");
        }

        Comparator<BoardGame> jaccardComparator =
                Comparator.comparingDouble(g -> getJaccardIndex(g, targetGame));

        return boardGames.stream()
                .filter(g -> !g.equals(targetGame))
                .filter(g -> getJaccardIndex(g, targetGame) != 0)
                .sorted(jaccardComparator.reversed()
                        .thenComparingInt(BoardGame::bggRank)
                        .thenComparingInt(BoardGame::id))
                .limit(n)
                .toList();
    }

    private static double getJaccardIndex(BoardGame left, BoardGame right) {
        if (left.mechanics().isEmpty() || right.mechanics().isEmpty()) {
            return 0;
        }

        Set<String> mechanicsIntersection = new HashSet<>(left.mechanics());
        mechanicsIntersection.retainAll(right.mechanics());

        Set<String> mechanicsUnion = new HashSet<>(left.mechanics());
        mechanicsUnion.addAll(right.mechanics());

        return mechanicsIntersection.size() * 1.0 / mechanicsUnion.size();
    }
}
