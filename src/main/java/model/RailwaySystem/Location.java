package model.RailwaySystem;

import java.util.Objects;

public final class Location {

    private final String country;
    private final TimeZone timeZone;

    public Location(String timeZone, String timeZoneGroup, String country) {
        this.timeZone = new TimeZone(timeZone, timeZoneGroup);
        this.country = country;
    }

    public String getTimeZone() {
        return timeZone.getTimeZone();
    }

    public String getTimeZoneGroup() {
        return timeZone.getTimeZoneGroup();
    }

    public String getCountry() {
        return country;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Location location = (Location) o;
        return Objects.equals(country, location.country) && Objects.equals(timeZone, location.timeZone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(country, timeZone);
    }
}
