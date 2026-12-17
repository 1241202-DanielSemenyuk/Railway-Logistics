package model.RailwaySystem.Schedule;

import java.time.LocalDateTime;

public class ScheduleEvent {
    private String stationName;
    private LocalDateTime arrivalTime;
    private LocalDateTime departureTime;
    private ScheduleStatus status;

    public ScheduleEvent(String stationName, LocalDateTime arrival, LocalDateTime departure, ScheduleStatus status) {
        this.stationName = stationName;
        this.arrivalTime = arrival;
        this.departureTime = departure;
        this.status = status;
    }

    public  String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public ScheduleStatus getStatus() {
        return status;
    }

    public void setStatus(ScheduleStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("Station: %s | Arr: %s | Dep: %s | Status: %s",
                stationName, arrivalTime, departureTime, status);
    }
}