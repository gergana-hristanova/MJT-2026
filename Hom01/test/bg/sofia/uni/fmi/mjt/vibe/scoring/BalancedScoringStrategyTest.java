package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BalancedScoringStrategyTest {
    private final ScoringStrategy strategy = new BalancedScoringStrategy();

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

    private final Model modelWithLimitedHeadroom = new Model(
            "pebble",
            Set.of(Capability.CODING, Capability.MULTILINGUAL),
            new BigDecimal("0.5"),
            2500,
            60000,
            0.55,
            3);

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
        assertEquals(0.6366666666666667, score, 1e-10,
                "Expected score to be 0.6366666666666667. Instead it is " + score);
    }

    @Test
    public void testScoreCalculatesCorrectlyWithLimitedHeadroom() {
        double score = strategy.score(modelWithLimitedHeadroom, prompt);
        assertEquals(0.5721428571428571, score, 1e-10,
                "Expected score to be 0.5721428571428571. Instead it is " + score);
    }
}
