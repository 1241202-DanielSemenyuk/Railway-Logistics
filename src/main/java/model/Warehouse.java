package model;

import warehouseMngt.ProductManagement;

import java.util.*;

/**
 * Represents a warehouse facility composed of multiple bays and a simple product management index.
 * <p>
 * Responsibilities:
 * - Keep track of bays and their coordinates.
 * - Unload and insert boxes into bays while updating the product index by SKU.
 * - Dispatch items by SKU using FIFO/priority rules defined by the underlying queues.
 * - Check allocation eligibility for orders without altering external behavior.
 * </p>
 *
 * Notes:
 * - Does not change business logic; only documentation was added.
 * - Uses ProductManagement to index boxes by SKU and peek/poll according to their natural order.
 *
 * @since 1.0
 */
public class Warehouse {

    private final String warehouseID;
    private ProductManagement<Box> productManagement;
    private Map<Coordinate,Bay> warehouseBays;
    private final int warehouseNum;


    /**
         * Creates a warehouse with an initial bay.
         * @param warehouseID unique identifier of the warehouse
         * @param aisleNumber aisle number of the initial bay
         * @param bayNumber bay number of the initial bay
         * @param bayCapacity capacity (number of boxes) for the initial bay
         */
        public Warehouse(String warehouseID, int aisleNumber, int bayNumber, int bayCapacity) {
        this.warehouseID = warehouseID;
        this.warehouseBays = new LinkedHashMap<>();
        this.productManagement = new ProductManagement<>();
        warehouseNum = Integer.parseInt(warehouseID.replace("W", "").trim());
        addBay(aisleNumber, bayNumber, bayCapacity);
    }

    /**
     * @return the unique identifier of this warehouse
     */
    public String getWarehouseID() {
        return warehouseID;
    }

    /**
     * Adds a new bay to the warehouse at the given aisle/bay numbers with the given capacity.
     * @param aisleNumber aisle number where the bay will be placed
     * @param bayNumber bay number within the aisle
     * @param bayCapacity maximum number of boxes for this bay
     */
    public void addBay( int aisleNumber, int bayNumber, int bayCapacity){

        Coordinate coordinate = new Coordinate(bayNumber,aisleNumber,warehouseNum);
        Bay bay = new Bay(coordinate,bayCapacity);
        warehouseBays.put(coordinate,bay);
    }

    /**
     * Attempts to unload the provided list of boxes into the warehouse bays in insertion order.
     * Boxes are also indexed in the product management structure by SKU.
     * If some boxes do not fit, the remaining boxes are returned (defensive copy) after trying all bays.
     * @param boxes list of boxes to unload (the list may be modified during processing)
     * @return empty list if all boxes were unloaded; otherwise a copy of the boxes left over
     */
    public List<Box> unloadBoxes(List<Box> boxes) {
        for (Bay bay : warehouseBays.values()) {
            while (!boxes.isEmpty() && bay.getCurrentCapacity() > 0) {
                Box box = boxes.removeFirst();
                String sku = box.getContent().getSku();

                bay.loadBox(box);
                productManagement.add(sku, box);
            }

            if (boxes.isEmpty()) {
                return Collections.emptyList();
            }
        }

        return new ArrayList<>(boxes);
    }



    /**
     * Returns a snapshot list of all bays currently registered in the warehouse.
     * @return list of bays in insertion order
     */
    public List<Bay> getBays(){
        return new ArrayList<>(warehouseBays.values());
    }

    /**
     * Builds a human-readable description of the warehouse and its bays.
     * @return formatted string containing the warehouse ID and bay details
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Warehouse ID: ").append(warehouseID).append("\n\n");
        sb.append("Bays:\n\n");

        for (Bay bay : warehouseBays.values()) {
            sb.append(bay.toString());
        }

        return sb.toString();
    }

    /**
     * Dispatches a requested quantity for a given SKU, printing progress to standard output.
     * @param sku the SKU to dispatch
     * @param requestedQuantity total quantity requested
     */
    public void dispatchItem(String sku, int requestedQuantity) {
        dispatch(sku, requestedQuantity);
    }

    /**
     * Internal dispatch logic that consumes stock from boxes according to the productManagement order.
     * Writes messages to standard output describing removals and remaining quantities.
     * @param sku the SKU to dispatch
     * @param requestedQuantity total quantity to fulfill
     */
    private void dispatch(String sku, int requestedQuantity) {
        int remaining = requestedQuantity;

        while (remaining > 0) {

            Box box = productManagement.peek(sku);

            if (box == null) {
                System.out.println("Not enough stock in the warehouse to fulfill request of " + requestedQuantity + " units for SKU: " + sku);
                return;
            }

            Item item = box.getContent();
            int boxQuantity = box.getQuantity();

            if (boxQuantity > remaining) {

                box.removeStock(remaining);
                System.out.println(box);
                System.out.println("Removed " + remaining + " units of " + item.getName() + " from the warehouse.");
                System.out.println("There are " + box.getQuantity() + " units of " + item.getName() + " remaining!");
                remaining = 0;

            } else {

                System.out.println("Removed " + boxQuantity + " units of " + item.getName() + " from the warehouse.");
                remaining -= boxQuantity;
                removeBoxFromWarehouse(box);
                System.out.println(box);

            }
        }

        if (remaining == 0) {
            System.out.println("Requested quantity fulfilled for SKU: " + sku);
        }
    }

    /**
     * Checks the eligibility of a specific quantity of an item identified by its SKU.
     * This public method delegates the actual check to the private method.
     *
     * @param sku               The SKU of the item to check.
     * @param requestedQuantity The requested quantity of the item.
     * @return The quantity that could not be fulfilled (0 if the full quantity can be allocated).
     */
    public int checkItemEligibility(String sku, int requestedQuantity,List<AllocationRow> allocationRowList,Order order,OrderLine line) {
        return checkEligibility(sku, requestedQuantity,allocationRowList,order,line);
    }

    /**
     * Private method that checks the eligibility of an item by removing stock from available boxes
     * until the requested quantity is fulfilled or no more stock is available.
     *
     * @param sku               The SKU of the item to check.
     * @param requestedQuantity The requested quantity of the item.
     * @return The quantity that could not be fulfilled (0 if the full quantity can be allocated).
     */
    private int checkEligibility(String sku, int requestedQuantity,List<AllocationRow> allocationRowList,Order order,OrderLine line) {
        int remaining = requestedQuantity;

        while (remaining > 0) {

            Box box = productManagement.peek(sku);

            if (box == null) {
                return remaining;
            }

            int boxQuantity = box.getQuantity();

            if (boxQuantity > remaining) {

                box.removeStock(remaining);
                System.out.println("Removed " + remaining + " units of " + box.getContent().getName() + " ( " + sku + " ) " + " from " + box.getBoxID() + " located at " + box.getCoordinate());
                allocationRowList.add(new AllocationRow(order.getOrderId(),line.getLineNo(),box,remaining));
                remaining = 0;

            } else {
                remaining -= boxQuantity;
                System.out.println("Removed " + boxQuantity + " units of " + box.getContent().getName() + " ( " + sku + " ) " + " from " + box.getBoxID() + " located at " + box.getCoordinate());
                allocationRowList.add(new AllocationRow(order.getOrderId(),line.getLineNo(),box,boxQuantity));
                removeBoxFromWarehouse(box);
            }
        }

        return remaining;
    }

    /**
     * Removes a box from the warehouse.
     * This includes removing the item from the product management system
     * and deleting the box from the corresponding bay.
     *
     * @param box The box to be removed from the warehouse.
     */
    private void removeBoxFromWarehouse(Box box) {
        Bay b = warehouseBays.get(box.getCoordinate());
        productManagement.remove(box.getContent().getSku());
        b.deleteBox(box);
    }

    /**
     * Inserts returned boxes back into the warehouse. Boxes are sorted according to their natural order
     * (e.g., expiry and receivedAt) before unloading so that productManagement queues remain consistent.
     * @param boxes list of returned boxes to insert
     * @return the same list instance passed in (for chaining), after unloading has been attempted
     */
    public List<Box> insertReturnedBoxes(List<Box> boxes) {
        Collections.sort(boxes);
        unloadBoxes(boxes);
        return boxes;
    }



}
