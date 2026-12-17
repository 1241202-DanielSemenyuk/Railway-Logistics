package graph;

import java.util.Objects;

/**
 * Represents a railway station.
 * Each station has an identifier, a name and geographic coordinates.
 */
public class Station {

    /** Unique station identifier */
    private final int id;

    /** Station name */
    private final String name;

    /** Latitude coordinate */
    private final double lat;

    /** Longitude coordinate */
    private final double lon;

    /** X coordinate used for visualization */
    private final double x;

    /** Y coordinate used for visualization */
    private final double y;

    /**
     * Creates a station.
     *
     * @param id unique station identifier
     * @param name station name
     * @param lat latitude coordinate
     * @param lon longitude coordinate
     * @param x x coordinate
     * @param y y coordinate
     */
    public Station(int id, String name, double lat, double lon, double x, double y) {
        this.id = id;
        this.name = name;
        this.lat = lat;
        this.lon = lon;
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the station identifier.
     *
     * @return station id
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the station name.
     *
     * @return station name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the x coordinate.
     *
     * @return x coordinate
     */
    public double getX() {
        return x;
    }

    /**
     * Returns the y coordinate.
     *
     * @return y coordinate
     */
    public double getY() {
        return y;
    }

    /**
     * Returns the longitude coordinate.
     *
     * @return longitude coordinate
     */
    public double getLat() {
        return lat;
    }

    /**
     * Returns the latitude coordinate.
     *
     * @return latitude coordinate
     */
    public double getLon() {
        return lon;
    }

    /**
     * Checks if two stations are equal.
     * Stations are equal if they have the same identifier.
     *
     * @param o object to compare
     * @return true if stations are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Station station = (Station) o;
        return id == station.id;
    }

    /**
     * Returns the hash code of the station.
     *
     * @return hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a string representation of the station.
     *
     * @return string representation
     */
    @Override
    public String toString() {
        return String.format("%s (ID: %d)", name, id);
    }
}
