package graph;

/**
 * Represents a railway line connecting two stations.
 * A line has a distance, a capacity and an associated cost.
 */
public class Line {

    /** Distance between stations */
    private final double distance;

    /** Maximum capacity of the line */
    private final int capacity;

    /** Cost associated with using the line */
    private final double cost;

    /**
     * Creates a railway line.
     *
     * @param distance distance between stations
     * @param capacity maximum capacity
     * @param cost cost associated with the line
     */
    public Line(double distance, int capacity, double cost) {
        this.distance = distance;
        this.capacity = capacity;
        this.cost = cost;
    }

    /**
     * Returns the distance of the line.
     *
     * @return distance
     */
    public double getDistance() {
        return distance;
    }

    /**
     * Returns the capacity of the line.
     *
     * @return capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Returns the cost of the line.
     *
     * @return cost
     */
    public double getCost() {
        return cost;
    }

    /**
     * Returns a string representation of the line.
     *
     * @return string representation
     */
    @Override
    public String toString() {
        return String.format(
                "[Dist: %.2f km, Cap: %d, Custo: %.2f]",
                distance, capacity, cost
        );
    }

    /**
     * Checks if two lines are equal.
     * Lines are equal if distance, capacity and cost are the same.
     *
     * @param o object to compare
     * @return true if lines are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Line line = (Line) o;
        return Double.compare(line.distance, distance) == 0 &&
                capacity == line.capacity &&
                Double.compare(line.cost, cost) == 0;
    }

    /**
     * Returns the hash code of the line.
     *
     * @return hash code
     */
    @Override
    public int hashCode() {
        return java.util.Objects.hash(distance, capacity, cost);
    }
}