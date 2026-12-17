package model.RollingStock.RollingStockModel.LocomotiveModel;

import model.RollingStock.RollingStockModel.RollingStockType;

import java.util.List;

public final class DieselLocomotiveModel extends LocomotiveModel {

    private final double fuelCapacity;

    public DieselLocomotiveModel(LocomotiveModel model,double fuelCapacity) {
        super(model);
        this.fuelCapacity = fuelCapacity;
    }

    public DieselLocomotiveModel(DieselLocomotiveModel model) {
        this(model,model.fuelCapacity);
    }

    public DieselLocomotiveModel(double length, double width, double height, String maker, String model, double maxWeight, double maxSpeed, int numBogies, String bogiesConfiguration, List<Double> gauges, double operationalSpeed, double traction, double power, double fuelCapacity) {
        super(length,width,height,maker,model,maxWeight,maxSpeed,numBogies,bogiesConfiguration, RollingStockType.ELECTRIC_LOCOMOTIVE,gauges,operationalSpeed,traction,power);
        this.fuelCapacity = fuelCapacity;
    }

    public double getFuelCapacity() {
        return fuelCapacity;
    }
}
