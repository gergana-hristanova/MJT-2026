package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

import java.math.BigDecimal;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CheapestScoringStrategyTest {
    private final ScoringStrategy strategy = new CheapestScoringStrategy();

    private final Prompt prompt = new Prompt(
            "p1",
            Set.of(Capability.CODING),
            40000,
            new BigDecimal("5"),
            3000);

    private final Model model = new Model(
            "bolt",
            Set.of(Capability.CODING, Capability.FUNCTION_CALLING),
            new BigDecimal("4"),
            200,
            100000,
            0.70,
            2);

    private final Model freeModel = new Model(
            "free",
            Set.of(Capability.CODING),
            new BigDecimal("0"),
            1000,
            100000,
            0.50,
            1);

    @Test
    public void testScoreThrowsWithNullModel() {
        assertThrows(IllegalArgumentException.class,
                () -> strategy.score(null, prompt),
                "Expected score to throw an exception when model is null");
    }

    @Test
    public void testScoreThrowsWithNullPrompt() {
        assertThrows(IllegalArgumentException.class,
                () -> strategy.score(model, null),
                "Expected score to throw an exception when prompt is null");
    }

    @Test
    public void testScoreCalculatesCorrectlyWithValidInput() {
        double score = strategy.score(model, prompt);
        assertEquals(0.2, score, 1e-10,
                "Expected score to be 0.2. Instead it is " + score);
    }

    @Test
    public void testScoreIs1ForFreeModel() {
        double score = strategy.score(freeModel, prompt);
        assertEquals(1, score, 1e-10,
                "Expected score to be 1. Instead it is " + score);
    }
}
