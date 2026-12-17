package model.RollingStock.RollingStockModel.WagonModel;

import model.RollingStock.RollingStockModel.RollingStockModel;
import model.RollingStock.RollingStockModel.RollingStockType;

import java.util.List;

public class WagonModel extends RollingStockModel {

    private final double tare;
    private final double volume;
    private final double payload;
    private final WagonType wagonType;

    public WagonModel(WagonModel model) {
        super(model);
        this.tare = model.getTare();
        this.volume = model.getVolume();
        this.payload = model.getPayload();
        this.wagonType = WagonType.valueOf(model.getWagonType());
    }

    public WagonModel(RollingStockModel model, double tare, double volume, double payload, WagonType wagonType) {
        super(model);
        this.tare = tare;
        this.volume = volume;
        this.payload = payload;
        this.wagonType = wagonType;
    }

    public WagonModel(double length, double width, double height, String maker, String modelName,
                      double maxWeight, double maxSpeed, int numBogies, String bogiesConfiguration, List<Double> gauges,
                      double tare, double volume, double payload,WagonType wagonType) {
        super(length, width, height, maker, modelName, maxWeight, maxSpeed, numBogies, bogiesConfiguration,
                RollingStockType.WAGON, gauges);
        this.tare = tare;
        this.volume = volume;
        this.payload = payload;
        this.wagonType = wagonType;

    }

    public double getTare() {
        return tare;
    }

    public double getVolume() {
        return volume;
    }

    public double getPayload() {
        return payload;
    }

    public String getWagonType() {
        return wagonType.toString();
    }
}
