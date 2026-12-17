package DTO;

import model.Dimensions;
import model.RollingStock.Bogies;
import model.RollingStock.RollingStockModel.RollingStockType;

import java.util.HashSet;

public class ElectricLocomotiveModelDTO implements LocomotiveDTO {

    public final Dimensions dimensions;
    public final String maker;
    public final String model;
    public final double weight;
    public final double maxSpeed;
    public final Bogies bogies;
    public final HashSet<Double> gauges;
    public final RollingStockType rollingStockType;
    public final double traction;
    public final double power;
    public final double operationalSpeed;
    public final int frequency;
    public final int voltage;

    public ElectricLocomotiveModelDTO(Dimensions dimensions, String maker, String model, double weight,
                                      double maxSpeed, Bogies bogies, HashSet<Double> gauges,
                                      RollingStockType rollingStockType,double traction, double operationalSpeed, double power
                                      ,int frequency, int voltage) {
        this.dimensions = dimensions;
        this.maker = maker;
        this.model = model;
        this.weight = weight;
        this.maxSpeed = maxSpeed;
        this.bogies = bogies;
        this.gauges = gauges;
        this.rollingStockType = rollingStockType;
        this.frequency = frequency;
        this.voltage = voltage;
        this.traction = traction;
        this.operationalSpeed = operationalSpeed;
        this.power = power;
    }

    @Override
    public String toString() {
        return """
           \n------------------
           Maker: %s
           Model: %s
           Type: Electric
           Weight: %.2f tons
           Max Speed: %.2f km/h
           Operational Speed: %.2f km/h
           Traction: %.2f kN
           Power: %.2f MW
           Voltage: %d V
           Frequency: %d Hz
           %s
           Gauges: %s
           """.formatted(
                maker, model, weight, maxSpeed, operationalSpeed,
                traction, power, voltage, frequency,
                bogies != null ? bogies.toString() : "N/A",
                gauges != null ? gauges.toString() : "N/A"
        );
    }


}
