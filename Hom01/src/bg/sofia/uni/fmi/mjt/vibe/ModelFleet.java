package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelNotFoundException;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public final class ModelFleet {
    private final Set<Model> models = new HashSet<>();

    public Model register(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (!models.add(model)) {
            throw new ModelAlreadyExistsException("Model with the given id already exists");
        }

        return model;
    }

    public Model deregister(String modelId) {
        if (modelId == null) {
            throw new IllegalArgumentException("Model id cannot be null");
        }

        if (modelId.isBlank()) {
            throw new IllegalArgumentException("Model id cannot be blank");
        }

        Iterator<Model> iterator = models.iterator();
        while (iterator.hasNext()) {
            Model model = iterator.next();
            if (model.id().equals(modelId)) {
                iterator.remove();
                return model;
            }
        }

        throw new ModelNotFoundException("Model with the given id does not exist");
    }

    public List<Model> copyOfModels() {
        return List.copyOf(models);
    }
}
