package model.RailwaySystem;

import model.RollingStock.RailVehicle;
import model.RollingStock.RollingStockModel.LocomotiveModel.LocomotiveModel;

import java.util.List;

public class Travel {




    public static double calculateTimeTravel(RailVehicle vehicle, Line line){

        if (!vehicle.canTravel(line)){
            return  0;
        }

        double totalTimeTravel = 0;

        List<Segment> segmentList = line.getSegments();

        for(Segment segment : segmentList){

            double operationalSpeed = vehicle.getOperationalSpeed(segment);

            if(operationalSpeed == 0){
                return  0;
            }

            totalTimeTravel += calculateTimeInSegment(segment.getLength(),operationalSpeed);
        }

        return totalTimeTravel;
    }

    private static double calculateTimeInSegment(double distance, double speed){
        return (distance / 1000) / speed;
    }
}
