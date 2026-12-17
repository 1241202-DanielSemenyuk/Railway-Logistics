package DTO;

public class LocomotivesDTO {
    private String name;
    private String model;
    private String plateNumber;
    private double tractionPower; // in KGs
    private double power; // in HP
    private double length; // in meters
    private boolean isAssigned;

    public LocomotivesDTO(String name, String plateNumber, double tractionPower, double power, String model, double length, boolean isAssigned) {
        this.name = name;
        this.plateNumber = plateNumber;
        this.tractionPower = tractionPower;
        this.power = power;
        this.model = model;
        this.length = length;
        this.isAssigned = isAssigned;
    }

    public String getName() {
        return name;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public double getTractionPower() {
        return tractionPower;
    }

    public double getPower() {
        return power;
    }

    public String getModel() {
        return model;
    }

    public double getLength() {
        return length;
    }

    public boolean isAssigned() {
        return isAssigned;
    }
}
