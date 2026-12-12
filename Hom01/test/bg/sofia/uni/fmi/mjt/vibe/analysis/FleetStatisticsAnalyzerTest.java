package bg.sofia.uni.fmi.mjt.vibe.analysis;

import bg.sofia.uni.fmi.mjt.vibe.ModelFleet;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FleetStatisticsAnalyzerTest {
    @Test
    public void testAnalyzeThrowsWithNullObservedPrompts() {
        FleetStatisticsAnalyzer analyzer = new FleetStatisticsAnalyzer(new ModelFleet());

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.analyze(null),
                "Expected analyze to reject a null observed prompts list");
    }

    @Test
    public void testAnalyzeThrowsWhenObservedPromptsContainNull() {
        FleetStatisticsAnalyzer analyzer = new FleetStatisticsAnalyzer(new ModelFleet());

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.analyze(Collections.singletonList(null)),
                "Expected analyze to reject observed prompts list with null element");
    }

    @Test
    public void testCheapestModelIsSelectedByCost() {
        ModelFleet modelFleet = new ModelFleet();
        Model cheapModel = createModel("z-cheap", "1.0");
        Model expensiveModel = createModel("a-expensive", "2.0");
        modelFleet.register(expensiveModel);
        modelFleet.register(cheapModel);
        FleetStatisticsAnalyzer analyzer = new FleetStatisticsAnalyzer(modelFleet);

        assertEquals(cheapModel.id(), analyzer.analyze(List.of()).cheapestModelId(),
                "Expected cheapest model to be selected regardless of id order");
    }

    @Test
    public void testCheapestModelTieIsBrokenById() {
        ModelFleet modelFleet = new ModelFleet();
        Model laterIdModel = createModel("z-model", "1.0");
        Model earlierIdModel = createModel("a-model", "1.00");
        modelFleet.register(laterIdModel);
        modelFleet.register(earlierIdModel);
        FleetStatisticsAnalyzer analyzer = new FleetStatisticsAnalyzer(modelFleet);

        FleetStatistics statistics = analyzer.analyze(List.of());

        assertEquals(earlierIdModel.id(), statistics.cheapestModelId(),
                "Expected equal costs to be broken by ascending model id");
    }

    private static Model createModel(String id, String costPerKToken) {
        return new Model(
                id,
                Set.of(Capability.CODING),
                new BigDecimal(costPerKToken),
                500,
                10000,
                0.8,
                1);
    }
}
