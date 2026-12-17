package DTO;

import spatialQuerying.SpatialStation;

public class StationDTO {


    public String stationName;

    public double latitude;
    public double longitude;

    public String timeZone;
    public String timeZoneGroup;
    public String country;

    public boolean isCity;
    public boolean isMainStation;
    public boolean isAirport;

    public StationDTO(SpatialStation station) {
        this.stationName = station.getStationName();
        this.isMainStation = station.isMainStation();
        this.isAirport = station.isAirport();
        this.isCity = station.isCity();
        this.latitude = station.getLatitude();
        this.longitude = station.getLongitude();
        this.timeZone = station.getTimeZone();
        this.timeZoneGroup = station.getTimeZoneGroup();
        this.country = station.getCountry();
    }

    @Override
    public String toString() {
        return String.format(
                "%s (%s)  |  Location: %.5f, %.5f  |  Time Zone: %s (%s)  |  City: %s  |  Main: %s  |  Airport: %s\n",
                stationName,
                country,
                latitude,
                longitude,
                timeZone,
                timeZoneGroup,
                isCity ? "Yes" : "No",
                isMainStation ? "Yes" : "No",
                isAirport ? "Yes" : "No"
        );
    }

}
