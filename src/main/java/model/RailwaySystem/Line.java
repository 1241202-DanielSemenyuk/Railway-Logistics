package model.RailwaySystem;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public final class Line {

    private final int lineID;
    private final String name;
    private final List<Segment> segments;
    private final double gauge;
    private final String ownerVat;

    private double weightLimit;
    private boolean allElectric;

    public Line(String name, String ownerVat, double gauge, List<Segment> segments, int lineID) {
        this.gauge = gauge;
        this.ownerVat = ownerVat;
        this.segments = new LinkedList<>(segments);
        this.lineID = lineID;
        this.name = name;

        weightLimit = Double.MAX_VALUE; // Finds the max weight that the line supports
        allElectric = true;

        for (Segment segment : segments) {
            weightLimit = Math.min(segment.getMaxWeight(), weightLimit);
            allElectric &= segment.isElectric();
        }
    }

    public Line(String ownerVat, double gauge, int lineID, String name) {
        this.gauge = gauge;
        this.ownerVat = ownerVat;
        this.lineID = lineID;
        this.segments = new LinkedList<>();
        this.name = name;
    }

    public int getLineID() {
        return lineID;
    }

    public double getGauge() {
        return gauge;
    }

    public String getOwnerVat() {
        return ownerVat;
    }

    public List<Segment> getSegments() {
        return segments;
    }

    public void addSegment(Segment segment) {
        segments.add(segment);
    }

    public String getName() {
        return name;
    }

    public double getWeightLimit() {
        return weightLimit;
    }

    public boolean isLineElectric() {
        return allElectric;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        Line line = (Line) o;
        return lineID == line.lineID && name.equals(line.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(lineID + name);
    }
}
