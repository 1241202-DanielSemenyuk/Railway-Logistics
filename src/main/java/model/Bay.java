package model;

import java.util.*;

/**
 * Represents a storage bay within a warehouse.
 * <p>
 * A bay has a fixed capacity for boxes, maintains its own coordinates, and
 * provides operations to load, delete, move, and receive boxes during relocation.
 * </p>
 *
 * Design notes:
 * - The currentCapacity reflects the remaining free slots (capacity available).
 * - Boxes tracked in this bay also carry the bay coordinate when loaded here.
 *
 * @since 1.0
 */
public class Bay {
    private int bayNum;
    private int capacityBoxes;
    private int currentCapacity;
    private Coordinate coordinates;
    private Set<Box> boxes;

    /**
     * Constructs a bay with given numbers and capacity.
     * @param bayNum bay number within the aisle
     * @param capacityBoxes maximum number of boxes this bay can hold
     * @param aisleNum aisle number this bay belongs to
     */
    public Bay(int bayNum, int capacityBoxes, int aisleNum,int warehouseNum) {
        this.bayNum = bayNum;
        this.capacityBoxes = capacityBoxes;
        this.coordinates = new Coordinate(bayNum,aisleNum,warehouseNum);
        this.currentCapacity = capacityBoxes;
        this.boxes = new LinkedHashSet<>();
    }

    public Bay(Coordinate coordinates, int capacityBoxes) {
        this(coordinates.getBayNum(),capacityBoxes,coordinates.getAisleNum(),coordinates.getWarehouseNum());
    }


    /** Default no-arg constructor for frameworks/serialization. */
    public Bay() {}


    /**
     * @return the bay number within its aisle
     */
    public int getBayNumber() { return bayNum; }
    /**
     * @return the maximum number of boxes this bay can hold
     */
    public int getCapacityBoxes() { return capacityBoxes; }
    /**
     * @return the coordinates (bay and aisle) of this bay
     */
    public Coordinate getCoordinates() { return coordinates; }

    /**
     * Loads a single box into this bay, updating the box coordinate and bay capacity.
     * @param box the box to load
     */
    public void loadBox(Box box){
        boxes.add(box);
        box.setCoordinate(this.coordinates);
        currentCapacity--;

    }

    /**
     * Deletes a box from this bay, freeing one capacity unit if present.
     * @param box the box to remove
     * @return true if the box existed and was removed; false otherwise
     */
    public boolean deleteBox(Box box){
        if(boxes.contains(box)){
            boxes.remove(box);
            box = null;
            currentCapacity ++;
            return true;
        } else{
            System.out.println("The box you´re trying to remove doesn´t exist in this bay!");
            return false;
        }
    }

    /**
     * @return remaining free capacity (number of additional boxes this bay can still hold)
     */
    public int getCurrentCapacity() { return currentCapacity; }



    /**
     * Builds a human-readable representation of this bay, including capacity and content listing.
     * @return formatted string
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Bay (").append(coordinates.getAisleNum()).append(",").append(bayNum).append(")\n")
                .append(" [Capacity: ").append(currentCapacity).append("/").append(capacityBoxes).append("]")
                .append(", Coordinates: ").append(coordinates)
                .append("\nContent:\n");

        for(Box box : boxes){
            sb.append(box.toString());
        }

        return sb.toString();
    }


    //its returning directly the hashmap because its made for testing purposes
    /**
     * Returns the current set of boxes stored in this bay.
     * Note: returned set is the internal collection (intended for tests), do not modify externally.
     * @return set of boxes present in this bay
     */
    public Set<Box> getBoxes() {
        return boxes;
    }

    /**
     * Removes up to boxesToMove boxes from this bay to support relocation operations.
     * Adjusts current capacity accordingly.
     * @param boxesToMove number of boxes requested to move
     * @return list of boxes actually moved (may be fewer than requested)
     */
    public List<Box> moveBoxes(int boxesToMove) {
        List<Box> movedBoxes = new ArrayList<>();
        if(currentCapacity != 0){
            boxesToMove = Math.min(boxesToMove,currentCapacity);
        }

        Iterator<Box> iterator = boxes.iterator();
        while (boxesToMove != 0 && iterator.hasNext()) {
            Box b = iterator.next();
            currentCapacity ++;
            movedBoxes.add(b);
            iterator.remove();
            boxesToMove--;
        }
        return movedBoxes;
    }

    /**
     * Receives a list of boxes during relocation and loads them into this bay;
     * updates their coordinates and bay capacity.
     * @param b boxes to load
     */
    public void loadBoxes(List<Box> b){
        boxes.addAll(b);
        for(Box box: b){
            box.setCoordinate(this.coordinates);
        }
        currentCapacity -= b.size();
    }
}
