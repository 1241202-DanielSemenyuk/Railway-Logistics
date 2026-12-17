package model.RollingStock;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a freight unit composed of a collection of wagons.
 * A freight groups wagons that travel together as part of a train.
 */
public final class Freight {

    private final List<Wagon> wagons;
    private int freightID;
    private double totalWeight;
    private double maxSpeed;

    private int originId;
    private int destinationId;
    private java.util.Date creationDate;
    private int freightType;

    /**
     * Creates a freight composed of the given wagons.
     *
     * @param wagons the wagons included in this freight
     */
    public Freight(int freightID, int originId, int destinationId, java.util.Date creationDate, int freightType,
            List<Wagon> wagons) {
        this.freightID = freightID;
        this.originId = originId;
        this.destinationId = destinationId;
        this.creationDate = creationDate;
        this.freightType = freightType;
        this.maxSpeed = Double.MAX_VALUE;
        this.wagons = new ArrayList<>(wagons);
        setUp();
    }

    /**
     * Calculates the total weight of all wagons in this freight.
     */
    private void setUp() {
        totalWeight = 0;
        for (Wagon wagon : wagons) {
            totalWeight += wagon.getWeightOnTrack();
            maxSpeed = Math.min(wagon.getModel().getMaxSpeed(), maxSpeed);
        }
    }

    /**
     * Returns the list of wagons in this freight.
     *
     * @return list of wagons
     */
    public List<Wagon> getWagons() {
        return wagons;
    }

    /**
     * Returns the total weight of the freight.
     *
     * @return total weight in tons
     */
    public double getTotalWeight() {
        return totalWeight;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public int getFreightID() {
        return freightID;
    }

    public int getOriginId() {
        return originId;
    }

    public int getDestinationId() {
        return destinationId;
    }

    public java.util.Date getCreationDate() {
        return creationDate;
    }

    public int getFreightType() {
        return freightType;
    }
}
