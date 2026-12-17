package model.RollingStock;

import model.RailwaySystem.Line;
import model.RailwaySystem.Segment;

public interface RailVehicle {

    double getOperationalSpeed(Segment segment);
    boolean canTravel(Line line);

}