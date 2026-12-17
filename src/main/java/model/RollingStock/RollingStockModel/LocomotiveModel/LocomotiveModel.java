package model.RollingStock.RollingStockModel.LocomotiveModel;

import model.RollingStock.RollingStockModel.RollingStockModel;
import model.RollingStock.RollingStockModel.RollingStockType;

import java.util.List;

public abstract class LocomotiveModel extends RollingStockModel {

    protected final double operationalSpeed;
    protected final double traction;
    protected final double power;

    public LocomotiveModel(LocomotiveModel model) {
        super(model);
        this.operationalSpeed = model.getOperationalSpeed();
        this.traction = model.getTraction();
        this.power = model.getPower();
    }

    public LocomotiveModel(RollingStockModel model, double operationalSpeed, double traction, double power) {
        super(model);
        this.operationalSpeed = operationalSpeed;
        this.traction = traction;
        this.power = power;
    }

    public LocomotiveModel(double length, double width, double height, String maker, String model,
                           double maxWeight, double maxSpeed, int numBogies,
                           String bogiesConfiguration, RollingStockType rollingStockType, List<Double> gauges,
                           double operationalSpeed, double traction, double power) {
        super(length,width,height,maker,model,maxWeight,maxSpeed,numBogies,bogiesConfiguration,rollingStockType,gauges);
        this.operationalSpeed = operationalSpeed;
        this.traction = traction;
        this.power = power;
    }

    public double getOperationalSpeed() {
        return operationalSpeed;
    }
    public double getTraction() {
        return traction;
    }
    public double getPower() {
        return power;
    }

    public boolean isElectric(){
        return rollingStockType == RollingStockType.ELECTRIC_LOCOMOTIVE;
    }
}
