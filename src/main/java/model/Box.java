package model;

import repository.ItemRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a physical box stored in the warehouse containing a certain quantity of an Item.
 * <p>
 * Each box has a unique ID, references its item content via SKU (resolved through ItemRepository),
 * tracks quantities, received/expiry dates, and its coordinate inside the warehouse when loaded.
 * The natural ordering prioritizes earliest expiry date, then earliest receivedAt, and finally boxID.
 * </p>
 *
 * @since 1.0
 */
public class Box implements Comparable<Box> {
    private String boxID;
    private Item content;
    private int quantity;
    private LocalDateTime receivedAt;
    private LocalDate expiryDate;
    private Coordinate coordinate;

    private final ItemRepository repo =  ItemRepository.getInstance();

    /**
     * Constructs a box without expiry date set.
     * @param boxID unique box identifier
     * @param sku SKU of the contained item (resolved via ItemRepository)
     * @param quantity number of item units in the box
     * @param receivedAt timestamp when the box was received
     */
    public Box(String boxID, String sku, int quantity, LocalDateTime receivedAt) {
        this.boxID = boxID;
        this.content = addItem(sku);
        this.quantity = quantity;
        this.receivedAt = receivedAt;
        this.expiryDate = null;
        this.coordinate = null;
    }

    /** Default no-arg constructor for frameworks/serialization. */
    public Box(){};

    /**
     * Constructs a box with an expiry date.
     * @param boxID unique box identifier
     * @param sku SKU of the contained item
     * @param quantity number of item units
     * @param receivedAt received timestamp
     * @param expiryDate expiry date for the item batch
     */
    public Box(String boxID, String sku, int quantity, LocalDateTime receivedAt, LocalDate expiryDate) {
       this(boxID, sku, quantity, receivedAt);
        this.expiryDate = expiryDate;
    }



    /**
     * Resolves and assigns the Item for a given SKU using the ItemRepository.
     * @param sku the SKU to resolve
     * @return the Item corresponding to the SKU, or null if unknown
     */
    public Item addItem(String sku){
        return repo.getBySku(sku);
    }

    /**
     * @return the expiry date of the item batch in this box, or null if not set
     */
    public LocalDate getItemExpiryDate(){
        return this.expiryDate;
    }

    /**
     * Sets the coordinate where the box is stored in the warehouse.
     * @param coordinate the location to set (defensively copied)
     */
    public void setCoordinate(Coordinate coordinate){
        this.coordinate = new Coordinate(coordinate);
    }

    /**
     * @return the current coordinate of the box, or null if not placed
     */
    public Coordinate getCoordinate(){
        return this.coordinate;
    }

    /**
     * Sets the expiry date for the item batch contained in this box.
     * @param date expiry date to set
     */
    public void setItemExpiryDate(LocalDate date){
        this.expiryDate = date;
    }

    /**
     * @return the unique box identifier
     */
    public String getBoxID() {
        return boxID;
    }

    /**
     * Sets the unique box identifier.
     * @param boxID the identifier to set
     */
    public void setBoxID(String boxID) {
        this.boxID = boxID;
    }

    /**
     * @return current quantity stored in the box
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Sets the quantity.
     * @param quantity new quantity to set
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * @return the Item contained in this box
     */
    public Item getContent() {
        return content;
    }

    /**
     * Sets the item content.
     * @param content the Item to set
     */
    public void setContent(Item content) {
        this.content = content;
    }


    /**
     * @return the timestamp when the box was received
     */
    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    /**
     * Sets the receivedAt timestamp.
     * @param receivedAt the timestamp to set
     */
    public void setReceivedAt(LocalDateTime receivedAt) {
        this.receivedAt = receivedAt;
    }

    /**
     * Returns a string with the box attributes for logging/debugging.
     * @return formatted string
     */
    @Override
    public String toString() {
        return "Box [ Identifier: " + boxID +
                ", Content: " + content +
                ", Quantity: " + quantity +
                ", Received At: " + receivedAt +
                ", Expiricy Date: " + expiryDate + "]\n";
    }


    /**
     * Verifies if the box has at least the specified amount of units.
     * @param amount amount requested
     * @return true if there is enough stock, false otherwise
     */
    public boolean checkStock(int amount) {
        return amount <= quantity;
    }

    /**
     * Removes units from stock without validation.
     * Caller should ensure availability via checkStock or own logic.
     * @param amount units to remove
     */
    public void removeStock(int amount){
        quantity -= amount;
    }

    //implementing business logic

    /**
     * Natural ordering for boxes: earlier expiry first; if equal or absent, earlier receivedAt;
     * finally, lexicographic boxID.
     * @param box other box to compare to
     * @return negative, zero, or positive as this box precedes, equals, or follows the other
     */
    @Override
    public int compareTo(Box box) {
        if (this.getItemExpiryDate() == null && box.getItemExpiryDate() != null)
            return 1;
        if (this.getItemExpiryDate() != null && box.getItemExpiryDate() == null)
            return -1;
        if (this.getItemExpiryDate() != null && box.getItemExpiryDate() != null) {
            int cmp = this.getItemExpiryDate().compareTo(box.getItemExpiryDate());
            if (cmp != 0)
                return cmp;
        }

        int cmpReceived = this.getReceivedAt().compareTo(box.getReceivedAt());
        if (cmpReceived != 0)
            return cmpReceived;

        return this.getBoxID().compareTo(box.getBoxID());
    }

    /**
     * Two boxes are equal if they share the same boxID.
     * @param o other object
     * @return true if equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Box box = (Box) o;
        return Objects.equals(boxID, box.boxID);
    }

    /**
     * Hash code based solely on boxID, consistent with equals.
     * @return hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(boxID);
    }

}
