package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FastestScoringStrategyTest {
    private final ScoringStrategy strategy = new FastestScoringStrategy();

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

    private final Model instantModel = new Model(
            "instant",
            Set.of(Capability.CODING),
            new BigDecimal("1"),
            0,
            100000,
            0.80,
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
        assertEquals(0.8333333333333334, score, 1e-10,
                "Expected score to be 0.8333333333333334. Instead it is " + score);
    }

    @Test
    public void testScoreIs1ForInstantModel() {
        double score = strategy.score(instantModel, prompt);
        assertEquals(1.0, score, 1e-10,
                "Expected score to be 1.0. Instead it is " + score);
    }
}
