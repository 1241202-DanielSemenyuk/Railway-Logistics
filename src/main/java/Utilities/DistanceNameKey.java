package Utilities;

import java.util.Objects;

public class DistanceNameKey {
    private final double distanceKm;
    private final String name;

    public DistanceNameKey(double distanceKm, String name) {
        this.distanceKm = distanceKm;
        this.name = name == null ? "" : name;
    }

    public double getDistanceKm() { return distanceKm; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if(!(o instanceof DistanceNameKey)) return false;
        DistanceNameKey that = (DistanceNameKey) o;
        return Double.compare(that.distanceKm, distanceKm) == 0 && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(distanceKm, name);
    }
}
