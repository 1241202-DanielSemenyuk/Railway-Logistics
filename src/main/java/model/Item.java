package model;

import java.time.LocalDate;

/**
 * Domain model representing a catalog item that can be stored inside boxes.
 * <p>
 * Holds immutable identity (SKU) and basic descriptive attributes such as name,
 * category, unit, volume and unit weight.
 * </p>
 *
 * @since 1.0
 */
public class Item {
    private String sku;
    private String name;
    private String category;
    private String unit;
    private double volume;
    private double unitWeight;

    /**
     * Constructs an Item.
     * @param sku unique stock keeping unit identifier
     * @param name human-readable item name
     * @param category category classification
     * @param unit unit of measure (e.g., kg, L, pcs)
     * @param volume per-unit volume
     * @param unitWeight per-unit weight
     */
    public Item(String sku, String name, String category, String unit, double volume, double unitWeight) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.volume = volume;
        this.unitWeight = unitWeight;
    }

    /** Default constructor for frameworks and serialization. */
    public Item() {

    }

    /**
     * @return the unique SKU of the item
     */
    public String getSku() { return sku; }
    /**
     * @return the name of the item
     */
    public String getName() { return name; }
    /**
     * @return the item's category
     */
    public String getCategory() { return category; }
    /**
     * @return the unit of measure
     */
    public String getUnit() { return unit; }
    /**
     * @return the item volume per unit
     */
    public double getVolume() { return volume; }
    /**
     * @return the item weight per unit
     */
    public double getUnitWeight() { return unitWeight; }

    /**
     * Sets the SKU.
     * @param sku the unique identifier to set
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Sets the item name.
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the category.
     * @param category the category to set
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Sets the unit of measure.
     * @param unit the unit to set
     */
    public void setUnit(String unit) {
        this.unit = unit;
    }

    /**
     * Sets the volume per unit.
     * @param volume the volume to set
     */
    public void setVolume(double volume) {
        this.volume = volume;
    }

    /**
     * Sets the weight per unit.
     * @param unitWeight the weight to set
     */
    public void setUnitWeight(double unitWeight) {
        this.unitWeight = unitWeight;
    }


    /**
     * Returns a string representation of the item.
     * @return formatted string with all attributes
     */
    @Override
    public String toString() {
        return category;
    }
}

