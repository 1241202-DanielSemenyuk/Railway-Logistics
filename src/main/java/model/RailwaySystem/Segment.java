package model.RailwaySystem;

public final class Segment {

    private final int id;
    private final double length;
    private final int numTracks;
    private final double maxWeight;
    private final boolean isElectric;
    private Siding siding;

    public Segment(int id, double length, int numTracks, double maxWeight, boolean isElectric) {
        this.id = id;
        this.length = length;
        this.numTracks = numTracks;
        this.maxWeight = maxWeight;
        this.isElectric = isElectric;
    }

    public Segment(int id, double length, int numTracks, double maxWeight, boolean isElectric,
            double sidingPos, double sidingLength) {

        this(id, length, numTracks, maxWeight, isElectric);
        this.siding = new Siding(0, sidingPos, sidingLength); // Default ID 0 for siding if not provided? Needs Siding
                                                              // update.
    }

    public Segment(int id, double length, int numTracks, double maxWeight, boolean isElectric, Siding siding) {
        this(id, length, numTracks, maxWeight, isElectric);
        this.siding = siding;
    }

    public int getId() {
        return id;
    }

    public double getLength() {
        return length;
    }

    public int getNumTracks() {
        return numTracks;
    }

    public double getMaxWeight() {
        return maxWeight;
    }

    public boolean isElectric() {
        return isElectric;
    }

    public boolean isSingleTrack() {
        return numTracks == 1;
    }

    public Siding getSiding() {
        return siding;
    }

    public boolean hasSiding() {
        return siding != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Segment segment = (Segment) o;
        return id == segment.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
