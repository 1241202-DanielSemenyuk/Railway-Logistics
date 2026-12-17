package model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;


/**
 * Represents a trolley used for packing allocation rows based on weight constraints.
 * Each trolley has a maximum weight capacity and tracks its current weight and contents.
 */
public class Trolley {

    /**
     * The current total weight of items in the trolley.
     */
    private double currentWeight;

    /**
     * The maximum weight the trolley can carry.
     */
    private double maxWeight;

    /**
     * The list of allocation rows (items) packed into the trolley.
     */
    private List<AllocationRow> allocationRows;

    /**
     * Constructs a Trolley with a specified maximum weight by the user.
     *
     * @param maxWeight the maximum weight the trolley can carry
     */
    public Trolley(double maxWeight){
        allocationRows = new LinkedList<>();
        this.maxWeight = maxWeight;
        currentWeight = 0;
    }

    /**
     * Returns the current weight of the trolley.
     *
     * @return the current weight
     */
    public double getCurrentWeight() {
        return currentWeight;
    }

    /**
     * Returns the maximum weight the trolley can carry.
     *
     * @return the maximum weight
     */
    public double getMaxWeight() {
        return maxWeight;
    }

    /**
     * Sets the current weight of the trolley.
     *
     * @param currentWeight the new current weight
     */
    public void setCurrentWeight(double currentWeight) {
        this.currentWeight = currentWeight;
    }

    /**
     * Sets the maximum weight of the trolley.
     *
     * @param maxWeight the new maximum weight
     */
    public void setMaxWeight(double maxWeight) {
        this.maxWeight = maxWeight;
    }


    /**
     * Returns the list of allocation rows currently packed in the trolley.
     *
     * @return the list of AllocationRow objects
     */
    public List<AllocationRow> getAllocationRows() {
        return allocationRows;
    }


    /**
     * Attempts to add an allocation row (box) to the trolley.
     * The box is only added if it does not exceed the trolley's maximum weight.
     *
     * @param row the AllocationRow to be added
     * @return true if the box was successfully added; false otherwise
     */
    public boolean addBox(AllocationRow row) {
        if (currentWeight + row.getAllocatedWeight() <= maxWeight) {
            allocationRows.add(row);
            currentWeight += row.getAllocatedWeight();
            return true;
        }
        return false;
    }

}
