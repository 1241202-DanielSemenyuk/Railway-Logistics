package DTO;

import java.time.LocalDateTime;

public class PathSegmentDTO {
    public int trainID;
    public int lineID;
    public LocalDateTime arrival;
    public LocalDateTime departure;

    public PathSegmentDTO(int trainID, int lineID, LocalDateTime arrival, LocalDateTime departure) {
        this.trainID = trainID;
        this.lineID = lineID;
        this.arrival = arrival;
        this.departure = departure;
    }

    public int getTrainID() {
        return trainID;
    }

    public int getLineID() {
        return lineID;
    }

    public LocalDateTime getArrivalTime() {
        return arrival;
    }

    public LocalDateTime getDepartureTime() {
        return departure;
    }
}
