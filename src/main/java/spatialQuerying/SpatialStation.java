package spatialQuerying;

import model.RailwaySystem.Location;
import model.RailwaySystem.Position;

import java.util.Objects;

public final class SpatialStation {

    private final String stationName;

    private final Location location;
    private final Position position;

    private final boolean isCity;
    private final boolean isMainStation;
    private final boolean isAirport;


    public SpatialStation(String country, String timeZone, String timeZoneGroup, String stationName, double latitude, double longitude, boolean isCity, boolean isMainStation, boolean isAirport) {

        this.stationName = stationName;

        this.position = new Position(latitude,longitude);

        this.location = new Location(timeZone, timeZoneGroup,country);

        this.isCity = isCity;
        this.isMainStation = isMainStation;
        this.isAirport = isAirport;
    }

    public String getCountry() {
        return location.getCountry();
    }

    public String getTimeZoneGroup() {
        return location.getTimeZoneGroup();
    }

    public String getTimeZone() {
        return location.getTimeZone();
    }

    public String getStationName() {
        return stationName;
    }


    public double getLatitude() {
        return position.getLatitude();
    }


    public double getLongitude() {
        return position.getLongitude();
    }

    public boolean isCity() {
        return isCity;
    }

    public boolean isMainStation() {
        return isMainStation;
    }

    public boolean isAirport() {
        return isAirport;
    }

    public Location getLocation() {
        return location;
    }

    @Override
    public String toString() {
        return "Station{" +
                "country='" + location.getCountry() + '\'' +
                ", timeZone='" + location.getTimeZone() + '\'' +
                ", timeZoneGroup='" + location.getTimeZoneGroup() + '\'' +
                ", stationName='" + stationName + '\'' +
                ", latitude=" + position.getLatitude() +
                ", longitude=" + position.getLongitude() +
                ", isCity=" + isCity +
                ", isMainStation=" + isMainStation +
                ", isAirport=" + isAirport +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SpatialStation station = (SpatialStation) o;
        return isCity == station.isCity && isMainStation == station.isMainStation && isAirport == station.isAirport && Objects.equals(stationName, station.stationName) && Objects.equals(location, station.location) && Objects.equals(position, station.position);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stationName, location, position, isCity, isMainStation, isAirport);
    }
}
