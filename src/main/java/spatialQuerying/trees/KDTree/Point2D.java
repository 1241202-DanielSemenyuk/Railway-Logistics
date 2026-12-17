package spatialQuerying.trees.KDTree;

/**
 * Represents a point in 2D space with x and y coordinates.
 */
class Point2D {
    final double x;
    final double y;

    /**
     * Constructs a Point2D with the given coordinates.
     *
     * @param x the x-coordinate
     * @param y the y-coordinate
     */
    Point2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the x-coordinate of the point.
     *
     * @return the x-coordinate
     */
    public double getX() {
        return x;
    }

    /**
     * Returns the y-coordinate of the point.
     *
     * @return the y-coordinate
     */
    public double getY() {
        return y;
    }

    /**
     * Checks whether this point is equal to another object.
     * Two points are equal if their x and y coordinates are both equal.
     *
     * @param o the object to compare
     * @return true if the points are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Point2D point = (Point2D) o;

        return Double.compare(point.x, x) == 0 && Double.compare(point.y, y) == 0;
    }

    /**
     * Returns a string representation of the point in the form (x,y).
     *
     * @return string representation of the point
     */
    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}
