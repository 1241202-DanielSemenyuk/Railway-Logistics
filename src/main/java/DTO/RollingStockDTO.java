package DTO;

import model.RollingStock.RollingStock;
import model.RollingStock.RollingStockModel.RollingStockModel;

public class RollingStockDTO {

    public final String ownerVat;
    public final String  number;
    public final RollingStockModel model;
    public final int service;


    public RollingStockDTO(String ownerVat, RollingStockModel model, int service, String number) {
        this.ownerVat = ownerVat;
        this.model = model;
        this.service = service;
        this.number = number;
    }
}

