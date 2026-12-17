package model;


/**
 * Represents an allocation of a specific quantity of a box from an order line.
 * Stores metadata such as the order ID, line number, allocated quantity, and calculated weight.
 */
public class AllocationRow {

    /**
     * The ID of the order to which this allocation belongs.
     */
    private final String orderID;

    /**
     * The line number within the order that this allocation refers to.
     */
    private final Integer orderLineNum;

    /**
     * The total weight of the allocated quantity of the box.
     * Calculated as unit weight × quantity allocated.
     */
    private final double allocatedWeight;

    /**
     * The box being allocated in this row.
     */
    private Box box;

    /**
     * The quantity of the box that has been allocated.
     */
    private Integer qtyAllocated;

    /**
     * Constructs an AllocationRow with the specified order ID, line number, box, and allocated quantity.
     * Calculates the allocated weight based on the box's unit weight and the quantity allocated.
     *
     * @param orderID       the ID of the order
     * @param orderLineNum  the line number within the order
     * @param box           the box being allocated
     * @param qtyAllocated  the quantity of the box allocated
     */
    public AllocationRow(String orderID,int orderLineNum,Box box,Integer qtyAllocated){
        this.orderID = orderID;
        this.orderLineNum=orderLineNum;
        this.box = box;
        this.qtyAllocated = qtyAllocated;
        this.allocatedWeight = box.getContent().getUnitWeight() * qtyAllocated;
    }


    /**
     * Returns the box associated with this allocation.
     *
     * @return the allocated Box
     */
    public Box getBox() {
        return box;
    }


    /**
     * Sets the box for this allocation.
     *
     * @param box the Box to associate with this allocation
     */
    public void setBox(Box box) {
        this.box = box;
    }


    /**
     * Returns the quantity of the box that has been allocated.
     *
     * @return the allocated quantity
     */
    public Integer getQtyAllocated() {
        return qtyAllocated;
    }


    /**
     * Sets the quantity of the box that has been allocated.
     *
     * @param qtyAllocated the new allocated quantity
     */
    public void setQtyAllocated(Integer qtyAllocated) {
        this.qtyAllocated = qtyAllocated;
    }


    /**
     * Returns the ID of the order this allocation belongs to.
     *
     * @return the order ID
     */
    public String getOrderID() {
        return orderID;
    }


    /**
     * Returns the line number of the order line this allocation refers to.
     *
     * @return the order line number
     */
    public int getLineNum() {
        return orderLineNum;
    }


    /**
     * Returns the total weight of the allocated items in this row.
     *
     * @return the allocated weight
     */
    public double getAllocatedWeight() {
        return allocatedWeight;
    }
}
