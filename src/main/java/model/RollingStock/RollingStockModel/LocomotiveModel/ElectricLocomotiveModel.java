package model.RollingStock.RollingStockModel.LocomotiveModel;

import model.RollingStock.RollingStockModel.RollingStockType;

import java.util.List;

public final class ElectricLocomotiveModel extends LocomotiveModel {

    private final int voltage;
    private final int frequency;

    public ElectricLocomotiveModel(LocomotiveModel model,int voltage, int frequency) {
        super(model);
        this.voltage = voltage;
        this.frequency = frequency;
    }

    public ElectricLocomotiveModel(ElectricLocomotiveModel model) {
        this(model,model.voltage,model.frequency);
    }

    public ElectricLocomotiveModel(double length, double width, double height, String maker, String model, double maxWeight, double maxSpeed, int numBogies, String bogiesConfiguration, List<Double> gauges, double operationalSpeed, double traction, double power, int voltage, int frequency) {
        super(length,width,height,maker,model,maxWeight,maxSpeed,numBogies,bogiesConfiguration, RollingStockType.ELECTRIC_LOCOMOTIVE,gauges,operationalSpeed,traction,power);
        this.voltage = voltage;
        this.frequency = frequency;
    }

    public int getVoltage() {
        return voltage;
    }
    public int getFrequency() {
        return frequency;
    }


}
