package model;

import java.util.Objects;

/**
 * Immutable coordinate representing a bay, aisle, and warehouse position inside a warehouse grid.
 * <p>
 * Natural ordering compares first by warehouse number, then bay number, and then aisle number.
 * Equality and hash code are based on all three fields.
 * </p>
 */
public class Coordinate implements Comparable<Coordinate> {
    private final int bayNum;
    private final int aisleNum;
    private final int warehouseNum;

    /**
     * Constructs a coordinate from warehouse, bay and aisle numbers.
     *
     * @param warehouseNum warehouse number
     * @param bayNum       bay number
     * @param aisleNum     aisle number
     */
    public Coordinate( int bayNum, int aisleNum,int warehouseNum) {
        this.warehouseNum = warehouseNum;
        this.bayNum = bayNum;
        this.aisleNum = aisleNum;
    }

    /**
     * Copy constructor.
     *
     * @param coordinate coordinate to copy
     */
    public Coordinate(Coordinate coordinate) {
        this(coordinate.bayNum, coordinate.aisleNum, coordinate.warehouseNum);
    }

    public int getWarehouseNum() {
        return warehouseNum;
    }

    public int getBayNum() {
        return bayNum;
    }

    public int getAisleNum() {
        return aisleNum;
    }

    @Override
    public String toString() {
        return "(Warehouse: "+warehouseNum+", Aisle: "+ aisleNum + ", Bay : " + bayNum + " )";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordinate)) return false;
        Coordinate that = (Coordinate) o;
        return warehouseNum == that.warehouseNum &&
                bayNum == that.bayNum &&
                aisleNum == that.aisleNum;
    }

    @Override
    public int hashCode() {
        return Objects.hash(warehouseNum, bayNum, aisleNum);
    }

    /**
     * Natural ordering: first by warehouse, then bay, then aisle.
     */
    @Override
    public int compareTo(Coordinate other) {
        if (this.warehouseNum != other.warehouseNum)
            return Integer.compare(this.warehouseNum, other.warehouseNum);
        if (this.aisleNum != other.aisleNum)
            return Integer.compare(this.aisleNum, other.aisleNum);
        return Integer.compare(this.bayNum, other.bayNum);
    }
}
