package bg.sofia.uni.fmi.mjt.boardgames.model;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record BoardGame(
        int id,
        String name,
        int yearPublished,
        int minPlayers,
        int maxPlayers,
        int playTime,
        int minAge,
        int usersRated,
        double ratingAverage,
        int bggRank,
        double complexityAverage,
        int ownedUsers,
        Set<String> mechanics,
        Set<String> domains) {

    private static final int TOKENS_PER_LINE = 14;
    private static final int MAX_RATING_AVERAGE = 10;
    private static final int MAX_COMPLEXITY_AVERAGE = 5;

    public BoardGame {
        if (id <= 0) {
            throw new IllegalArgumentException("Id must be positive");
        }
        if (name == null) {
            throw new IllegalArgumentException("Name cannot be null");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (bggRank <= 0) {
            throw new IllegalArgumentException("Bgg rank must be positive");
        }
        if (minPlayers < 0) {
            throw new IllegalArgumentException("Min players must be zero or positive");
        }
        if (maxPlayers < 0) {
            throw new IllegalArgumentException("Max players must be zero or positive");
        }
        if (playTime < 0) {
            throw new IllegalArgumentException("Play time must be zero or positive");
        }
        if (minAge < 0) {
            throw new IllegalArgumentException("Min age must be zero or positive");
        }
        if (usersRated < 0) {
            throw new IllegalArgumentException("Users rated must be zero or positive");
        }
        if (ownedUsers < 0) {
            throw new IllegalArgumentException("Owned users must be zero or positive");
        }
        if (!(0 <= ratingAverage && ratingAverage <= MAX_RATING_AVERAGE)) {
            throw new IllegalArgumentException("Rating average must be between 0 and " + MAX_RATING_AVERAGE);
        }
        if (!(0 <= complexityAverage && complexityAverage <= MAX_COMPLEXITY_AVERAGE)) {
            throw new IllegalArgumentException("Complexity average must be between 0 and " + MAX_COMPLEXITY_AVERAGE);
        }
    }

    public static BoardGame tryOf(String line) {
        try {
            return of(line);
        } catch (Exception e) {
            return null;
        }
    }

    public static BoardGame of(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Line cannot be null");
        }

        if (line.isEmpty()) {
            throw new IllegalArgumentException("Line cannot be empty");
        }

        String[] tokens = line.trim().split(";", -1);

        if (tokens.length != TOKENS_PER_LINE) {
            throw new IllegalArgumentException("Line has invalid number of tokens");
        }

        BoardGame boardGame;

        try {
            boardGame = tokensToBoardGame(tokens);
        } catch (Exception e) {
            //IllegalArgumentException is required by specifications
            throw new IllegalArgumentException(e.getMessage());
        }

        return boardGame;
    }

    private static BoardGame tokensToBoardGame(String[] tokens) {
        int i = 0;

        tokens = Arrays.stream(tokens).map(String::trim).toArray(String[]::new);

        int id = Integer.parseInt(tokens[i++]);
        String name = tokens[i++];
        int yearPublished = Integer.parseInt(tokens[i++]);
        int minPlayers = Integer.parseInt(tokens[i++]);
        int maxPlayers = Integer.parseInt(tokens[i++]);
        int playTime = Integer.parseInt(tokens[i++]);
        int minAge = Integer.parseInt(tokens[i++]);
        int usersRated = Integer.parseInt(tokens[i++]);
        double ratingAverage = Double.parseDouble(tokens[i++].replace(',', '.'));
        int bggRank = Integer.parseInt(tokens[i++]);
        double complexityAverage = Double.parseDouble(tokens[i++].replace(',', '.'));
        int ownedUsers = Integer.parseInt(tokens[i++]);

        Set<String> mechanics = collectionTokenToSet(tokens[i++]);
        Set<String> domains = collectionTokenToSet(tokens[i]);

        return new BoardGame(id, name, yearPublished, minPlayers, maxPlayers,
                playTime, minAge, usersRated, ratingAverage, bggRank,
                complexityAverage, ownedUsers, mechanics, domains);
    }

    private static Set<String> collectionTokenToSet(String token) {
        List<String> tokenAsList = Arrays.asList(token.split(","));

        return tokenAsList.stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }
}
