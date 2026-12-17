package model.RollingStock;

import model.RollingStock.RollingStockModel.RollingStockModel;

public abstract class RollingStock {

    protected final String number;
    protected final String ownerVat;
    protected final RollingStockModel model;
    protected final int service;

    public RollingStock(String number,String ownerVat, RollingStockModel model, int service) {
        this.ownerVat = ownerVat;
        this.model = model;
        this.service = service;
        this.number = number;
    }

    public String getOwnerVat() {
        return ownerVat;
    }
    public RollingStockModel getModel() {
        return model;
    }
    public int getService() {
        return service;
    }
    public String getNumber() {
        return number;
    }

    public abstract double getWeightOnTrack();
}
