package model.RailwaySystem;

import java.util.Objects;

public final class TimeZone {

    private final String timeZone;
    private final String timeZoneGroup;

    public TimeZone(String timeZone, String timeZoneGroup) {
        this.timeZone = timeZone;
        this.timeZoneGroup = timeZoneGroup;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public String getTimeZoneGroup() {
        return timeZoneGroup;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TimeZone timeZone1 = (TimeZone) o;
        return Objects.equals(timeZone, timeZone1.timeZone) && Objects.equals(timeZoneGroup, timeZone1.timeZoneGroup);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timeZone, timeZoneGroup);
    }
}
