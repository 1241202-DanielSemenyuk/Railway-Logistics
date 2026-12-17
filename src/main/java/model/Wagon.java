package model;

import repository.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;


/**
 * Represents a wagon that temporarily stores boxes before unloading them into a warehouse.
 * <p>
 * Provides basic repository-like operations to add/create boxes, list content, and unload
 * all boxes at once. Boxes are referenced by their unique box IDs.
 * </p>
 *
 * @since 1.0
 */
public class Wagon implements Repository<Box> {
    private String wagonId;
    private Map<String, Box> boxes;

    /**
     * Creates a wagon with an empty box map.
     * @param wagonId unique identifier of the wagon
     */
    public Wagon(String wagonId) {
        this.wagonId = wagonId;
        boxes = new HashMap<>();
    }

    /**
         * @return the unique identifier of this wagon
         */
        public String getWagonId() { return wagonId; }

    /**
     * Returns a defensive copy of the internal map of boxes keyed by boxID.
     * @return copy of boxes map
     */
    public Map<String, Box> getBoxes() {
        return new HashMap<>(boxes);
    }

    /**
     * Empties the wagon by returning all boxes and clearing the internal storage.
     * @return list of all boxes that were in the wagon
     */
    public List<Box> unloadBoxes() {
        List<Box> boxes = new ArrayList<>(this.boxes.values());
        this.boxes.clear();
        return boxes;
    }


    /**
     * Adds a box to the wagon, keyed by its boxID.
     * @param box the box to add
     * @return the same box instance for chaining
     */
    @Override
    public Box add(Box box) {
        boxes.put(box.getBoxID(), box);
        return box;
    }

    /**
     * Adds a box by parsing parts, delegating to create.
     * @param parts array with fields required to build a box
     * @return the created box
     */
    @Override
    public Box add(String[] parts) {
        return create(parts);
    }

    /**
     * Creates a Box from a string array: [ignoredIndex, boxID, sku, quantity, expiryDate?, receivedAt].
     * If the boxID already exists in the wagon, returns the existing box.
     * @param parts the string parts describing the box
     * @return the created or existing Box
     */
    @Override
    public Box create(String[] parts) {
        String boxID = parts[1];
        if(boxes.containsKey(boxID)){

            return boxes.get(boxID);
        }
        LocalDateTime receivedAt = null;
        if (parts.length > 5 && parts[5] != null && !parts[5].isEmpty()) {
            try {
                receivedAt = LocalDateTime.parse(parts[5]);
            } catch (java.time.format.DateTimeParseException e) {
                receivedAt = null;
            }
        }
        int quantity = 0;
        try {
            if (parts[3] != null && !parts[3].isEmpty()) {
                quantity = Integer.parseInt(parts[3]);
            }
        } catch (NumberFormatException e) {
            quantity = 0;
        }

        Box newBox = new Box(parts[1], parts[2], quantity, receivedAt);

        LocalDate expiryDate;
        if (parts[4] != null && !parts[4].isEmpty()) {
            try {
                expiryDate = LocalDate.parse(parts[4]);
                newBox.setItemExpiryDate(expiryDate);
            } catch (java.time.format.DateTimeParseException _) {
            }
        }

        boxes.put(boxID,newBox);
        return newBox;

    }

    /**
     * Retrieves a box by its identifier.
     * @param id the box ID
     * @return the box, or null if not present
     */
    public Box getBoxByID(String id) {
        return boxes.get(id);
    }


    /**
     * Prints a simple listing of the wagon contents to standard output.
     */
    @Override
    public void list() {
        System.out.println("Boxes in wagon " + wagonId + ":");
        for (Box box : boxes.values()) {
            System.out.println(box);
        }
    }
}
