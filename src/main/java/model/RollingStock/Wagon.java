package model.RollingStock;

import model.RollingStock.RollingStockModel.WagonModel.WagonModel;

public final class Wagon extends RollingStock {

    private int currentWeight;


    public Wagon(String number, WagonModel model, int service, String ownerVat) {
        super(number,ownerVat,model,service);
        currentWeight = 0;
    }

    @Override
    public double getWeightOnTrack() {
        return (model.getWeight() + currentWeight)/ model.getBogies().getBogiesNum();
    }

    public int getCurrentWeight() {
        return currentWeight;
    }

    @Override
    public String toString() {
        return "Wagon:" + number;
    }
}
