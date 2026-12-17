package repository;

import model.RollingStock.RollingStockModel.LocomotiveModel.LocomotiveModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public final class LocomotiveModelRepository {

    private static LocomotiveModelRepository instance;
    private HashMap<String,LocomotiveModel> models;

    private LocomotiveModelRepository() {
        models = new HashMap<>();
    }

    public static LocomotiveModelRepository getInstance() {
        if (instance == null) {
            instance = new LocomotiveModelRepository();
        }
        return instance;
    }

    public List<LocomotiveModel> getModels() {
        return new ArrayList<>(models.values());
    }

    public LocomotiveModel getModel(String id) {

        return models.get(id);
    }

    public void addModel(LocomotiveModel model) {
        models.put(model.getModel(),model);
    }
}
