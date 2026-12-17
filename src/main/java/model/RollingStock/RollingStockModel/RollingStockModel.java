package model.RollingStock.RollingStockModel;

import model.Dimensions;
import model.RollingStock.Bogies;

import java.util.HashSet;
import java.util.List;

public abstract class RollingStockModel {

    protected final Dimensions dimensions;
    protected final String maker;
    protected final String model;
    protected final double weight;
    protected final double maxSpeed;
    protected final Bogies bogies;
    protected final HashSet<Double> gauges;
    protected final RollingStockType rollingStockType;

    public RollingStockModel(RollingStockModel model) {
        this.dimensions = model.dimensions;
        this.maker = model.maker;
        this.model = model.model;
        this.weight = model.weight;
        this.maxSpeed = model.maxSpeed;
        this.bogies = model.bogies;
        this.rollingStockType = model.rollingStockType;
        this.gauges = model.gauges;
    }


    public RollingStockModel(Dimensions dimensions, String maker, String model, double weight, double maxSpeed, Bogies bogies, RollingStockType rollingStockType, List<Double> gauges) {
        this.dimensions = dimensions;
        this.maker = maker;
        this.model = model;
        this.weight = weight;
        this.maxSpeed = maxSpeed;
        this.bogies = bogies;
        this.rollingStockType = rollingStockType;
        this.gauges = new HashSet<>(gauges);
    }

    public RollingStockModel(double length, double width, double height, String maker, String model, double weight, double maxSpeed, int numBogies, String bogiesConfiguration, RollingStockType rollingStockType, List<Double> gauges) {
        this(new Dimensions(width,length,height),maker,model, weight,maxSpeed,new Bogies(bogiesConfiguration,numBogies),rollingStockType, gauges);
    }

    public Bogies getBogies() {
        return bogies;
    }

    public Dimensions getDimensions() {
        return dimensions;
    }

    public String getMaker() {
        return maker;
    }
    public String getModel() {
        return model;
    }

    public double getWeight() {
        return weight;
    }
    public double getMaxSpeed() {
        return maxSpeed;
    }

    public RollingStockType getRollingStockType() {
        return rollingStockType;
    }

    public HashSet<Double> getGauges() {
        return gauges;
    }

    public boolean hasGauge(double gauge) {
        return gauges.contains(gauge);
    }
}
