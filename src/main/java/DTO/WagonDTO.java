package DTO;

import model.GoodType;

public class WagonDTO {
    private String plateNumber;
    private int modelID;
    private String modelName;
    private int goodType;
    private double payloadCapacity; //in TONs
    private int homeFacilityID;
    private double wagonWeight; //in TONs
    private double length; //in meters
    private boolean isAssigned;

    public WagonDTO(String plateNumber, int modelID, String modelName, int goodType, double payloadCapacity, int homeFacilityID, double wagonWeight, double length, boolean isAssigned) {
        this.plateNumber = plateNumber;
        this.modelID = modelID;
        this.modelName = modelName;
        this.goodType = goodType;
        this.payloadCapacity = payloadCapacity;
        this.homeFacilityID = homeFacilityID;
        this.wagonWeight = wagonWeight;
        this.length = length;
        this.isAssigned = isAssigned;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public int getModelID() {
        return modelID;
    }

    public String getModelName() {
        return modelName;
    }

    public int getGoodType() {
        return goodType;
    }

    public double getPayloadCapacity() {
        return payloadCapacity * 1000; // Convert to KGs
    }

    public int getHomeFacilityID() {
        return homeFacilityID;
    }

    public double getWagonWeight() {
        return wagonWeight * 1000; // Convert to KGs
    }

    public double getLength() {
        return length;
    }

    public boolean isAssigned() {
        return isAssigned;
    }

}
