package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelNotFoundException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ModelFleetTest {
    private final Model model = new Model(
            "atlas",
            Set.of(Capability.CODING),
            new BigDecimal("1.5"),
            500,
            100000,
            0.9,
            2);

    @Test
    public void testRegisterReturnsRegisteredModel() {
        ModelFleet modelFleet = new ModelFleet();

        assertSame(model, modelFleet.register(model),
                "Expected register to return the same model instance");
        assertTrue(modelFleet.copyOfModels().contains(model),
                "Expected registered model to be in the fleet");
    }

    @Test
    public void testRegisterThrowsWithNullModel() {
        ModelFleet modelFleet = new ModelFleet();

        assertThrows(IllegalArgumentException.class,
                () -> modelFleet.register(null),
                "Expected register to throw an exception when model is null");
    }

    @Test
    public void testRegisterThrowsWhenModelIdAlreadyExists() {
        ModelFleet modelFleet = new ModelFleet();
        modelFleet.register(model);
        Model modelWithSameId = new Model(
                "atlas",
                Set.of(Capability.VISION),
                new BigDecimal("2"),
                1000,
                50000,
                0.7,
                1);

        assertThrows(ModelAlreadyExistsException.class,
                () -> modelFleet.register(modelWithSameId),
                "Expected register to reject a duplicate model id");
    }

    @Test
    public void testDeregisterReturnsAndRemovesModel() {
        ModelFleet modelFleet = new ModelFleet();
        modelFleet.register(model);

        assertSame(model, modelFleet.deregister("atlas"),
                "Expected deregister to return the removed model");
        assertTrue(modelFleet.copyOfModels().isEmpty(),
                "Expected removed model to no longer be in the fleet");
    }

    @Test
    public void testDeregisterThrowsWithNullOrBlankModelId() {
        ModelFleet modelFleet = new ModelFleet();

        assertThrows(IllegalArgumentException.class,
                () -> modelFleet.deregister(null),
                "Expected deregister to reject a null model id");
        assertThrows(IllegalArgumentException.class,
                () -> modelFleet.deregister(" "),
                "Expected deregister to reject a blank model id");
    }

    @Test
    public void testDeregisterThrowsWhenModelDoesNotExist() {
        ModelFleet modelFleet = new ModelFleet();

        assertThrows(ModelNotFoundException.class,
                () -> modelFleet.deregister("missing"),
                "Expected deregister to throw when model does not exist");
    }

    @Test
    public void testCopyOfModelsReturnsAnImmutableSnapshot() {
        ModelFleet modelFleet = new ModelFleet();
        List<Model> initialSnapshot = modelFleet.copyOfModels();
        modelFleet.register(model);
        List<Model> populatedSnapshot = modelFleet.copyOfModels();

        assertTrue(initialSnapshot.isEmpty(),
                "Expected earlier snapshot to remain unchanged");
        assertEquals(List.of(model), populatedSnapshot,
                "Expected snapshot to contain the registered model");
        assertThrows(UnsupportedOperationException.class,
                () -> populatedSnapshot.add(model),
                "Expected snapshot to be unmodifiable");
    }
}
