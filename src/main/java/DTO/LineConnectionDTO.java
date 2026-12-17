package DTO;

public class LineConnectionDTO {
    private int originId;
    private int destinationId;
    private double distance;

    public LineConnectionDTO(int originId, int destinationId, double distance) {
        this.originId = originId;
        this.destinationId = destinationId;
        this.distance = distance;
    }

    public int getOriginId() {
        return originId;
    }

    public int getDestinationId() {
        return destinationId;
    }

    public double getDistance() {
        return distance;
    }
}
