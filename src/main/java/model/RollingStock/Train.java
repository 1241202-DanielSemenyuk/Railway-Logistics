package model.RollingStock;

import model.RailwaySystem.Facility.Facility;
import model.RailwaySystem.Line;
import model.RailwaySystem.Segment;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;

/**
 * Represents a complete train composed of locomotives and freights.
 * A train determines its ability to travel based on wheel gauge compatibility
 * and total weight restrictions from railway lines.
 */
public final class Train implements RailVehicle {

    private final int identifier;
    private final List<Locomotive> locomotives;
    private final List<Freight> freights;

    private List<Facility> route;

    private HashSet<Double> commonGauges;
    private double totalWeight;
    private double slowestWagon;

    private final double maxLength;

    /**
     * Creates a new train with the given locomotives and freights.
     *
     * @param identifier  unique train identifier
     * @param locomotives the locomotives that power the train
     * @param freights    the freight groups (collections of wagons) attached to the
     *                    train
     * @param maxLength   the maximum length of the train
     */
    public Train(int identifier, List<Locomotive> locomotives, List<Freight> freights, double maxLength) {
        this.identifier = identifier;
        this.locomotives = locomotives;
        this.freights = freights;
        this.maxLength = maxLength;

        setUpLocomotives();
        setUpFreights();
    }

    /**
     * Calculates the total weight and common gauges based on the locomotives.
     * The gauges determine on which railway lines the train can operate.
     */
    private void setUpLocomotives() {
        if (locomotives.isEmpty()) {
            commonGauges = new HashSet<>();
            return;
        }

        // Start with gauges from the first locomotive
        commonGauges = new HashSet<>(locomotives.get(0).getLocomotiveModel().getGauges());

        // Accumulate weight and intersect gauges
        for (int i = 0; i < locomotives.size(); i++) {
            Locomotive loco = locomotives.get(i);
            totalWeight += loco.getWeightOnTrack();

            if (i > 0) {
                commonGauges.retainAll(loco.getLocomotiveModel().getGauges());
            }
        }
    }

    /**
     * Adds the weight of all freights to the train's total weight.
     * Freight does not contribute to gauge restrictions.
     */
    private void setUpFreights() {
        slowestWagon = Double.MAX_VALUE;
        for (Freight freight : freights) {
            totalWeight += freight.getTotalWeight();
            slowestWagon = Math.min(freight.getMaxSpeed(), slowestWagon);
        }
    }

    /**
     * Checks whether the train is able to travel on the given railway line.
     * The decision is based on wheel gauge compatibility and weight limit.
     *
     * @param line the line to validate against
     * @return true if the train can safely travel on the line
     */
    @Override
    public boolean canTravel(Line line) {

        if (!commonGauges.contains(line.getGauge())) {
            return false;
        }

        // Lines expect weight in kilograms
        if (line.getWeightLimit() < totalWeight * 1000) {
            return false;
        }

        return true;
    }

    /**
     * Computes the operational speed of the train for a given track segment.
     * The speed is determined by the combined performance of its locomotives.
     *
     * @param segment the track segment to evaluate
     * @return the operational speed in km/h
     */
    @Override
    public double getOperationalSpeed(Segment segment) {
        double operationalSpeed = 0;

        for (Locomotive locomotive : locomotives) {
            operationalSpeed += locomotive.getOperationalSpeed(segment);
        }

        return Math.min(slowestWagon, operationalSpeed);
    }

    public void setRoute(List<Facility> route) {
        this.route = new LinkedList<>(route);
    }

    public List<Facility> getRoute() {

        if (route == null) {
            return null;
        }

        return new LinkedList<>(route);
    }

    public int getIdentifier() {
        return identifier;
    }

    public double getTotalWeight() {
        return totalWeight;
    }

    public double getMaxLength() {
        return maxLength;
    }

    public List<Locomotive> getLocomotives() {
        return new ArrayList<>(locomotives);
    }

    public List<Freight> getFreights() {
        return new ArrayList<>(freights);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Train #").append(identifier).append(" ===\n");

        sb.append("  [Locomotives]:\n");
        for (Locomotive l : locomotives) {
            sb.append("    - ").append(l.toString()).append("\n");
        }

        sb.append("  [Freights]: ").append(freights.size()).append(" grupos\n");
        int i = 1;
        for (Freight f : freights) {
            sb.append("    Freight #").append(i++).append(" (").append(f.getTotalWeight()).append("t):\n");
            for (Wagon w : f.getWagons()) {
                sb.append("      -> ").append(w.toString()).append("\n");
            }
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Train train = (Train) o;
        return identifier == train.identifier;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(identifier);
    }
}
