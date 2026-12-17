package model.RollingStock;

import model.RailwaySystem.Line;
import model.RailwaySystem.Segment;
import model.RollingStock.RollingStockModel.LocomotiveModel.LocomotiveModel;
import model.RollingStock.RollingStockModel.RollingStockType;

public final class Locomotive extends RollingStock implements RailVehicle {

    private String name;

    public Locomotive(String number, LocomotiveModel model, int service, String ownerVat) {
        super(number, ownerVat, model, service);
    }

    public Locomotive(String number, LocomotiveModel model, int service, String ownerVat, String name) {
        super(number, ownerVat, model, service);
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public boolean isElectric() {
        return model.getRollingStockType() == RollingStockType.ELECTRIC_LOCOMOTIVE;
    }

    @Override
    public boolean canTravel(Line line) {

        if (!model.hasGauge(line.getGauge())) {
            return false;
        }

        if (line.getWeightLimit() < model.getWeight()) {
            return false;
        }

        if (!line.isLineElectric() && isElectric()) {
            return false;
        }

        return true;
    }

    @Override
    public double getOperationalSpeed(Segment segment) {

        if (isElectric() && !segment.isElectric()) {
            return 0;
        }

        return getLocomotiveModel().getOperationalSpeed();
    }

    public LocomotiveModel getLocomotiveModel() {
        return (LocomotiveModel) model;
    }

    public double getPower() {
        return getLocomotiveModel().getPower();
    }

    @Override
    public double getWeightOnTrack() {
        return model.getWeight() / model.getBogies().getBogiesNum();
    }

    @Override
    public String toString() {
        if (name != null && !name.isEmpty()) {
            return "Locomotive (" + number + "): " + name + " (" + model.getModel() + ")";
        } else {
            return "Locomotive(" + number + "): " + model.getModel();
        }
    }

}
