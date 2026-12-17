package model.RailwaySystem;

public final class Siding {
    private final int id;
    private final double startPosition; // Distância do início do segmento até ao início do siding
    private final double length; // Comprimento do siding

    public Siding(int id, double startPosition, double length) {
        this.id = id;
        this.startPosition = startPosition;
        this.length = length;
    }

    public int getId() {
        return id;
    }

    public double getStartPosition() {
        return startPosition;
    }

    public double getEndPosition() {
        return startPosition + length;
    }

    public double getLength() {
        return length;
    }

    public boolean canFitTrain(double trainLength) {
        return this.length >= trainLength;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Siding siding = (Siding) o;
        return id == siding.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}