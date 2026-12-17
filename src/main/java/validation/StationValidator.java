package validation;

import spatialQuerying.SpatialStation;

public class StationValidator extends Validation<SpatialStation> {
    @Override
    public void validate(SpatialStation station) {
        //required
        validateNotEmpty(station.getStationName(), "station", station.getStationName());
        validateNotEmpty(station.getCountry(), "country", station.getStationName());
        validateNotEmpty(station.getTimeZoneGroup(), "timeZoneGroup", station.getStationName());

        //latitude range [-90, 90]
        double lat = station.getLatitude();
        if (Double.isNaN(lat) || lat < -90 || lat > 90) {
            errorReporter.reportError(String.format("invalid latitude in station '%s': %s", station.getStationName(), Double.isNaN(lat) ? "NaN" : Double.toString(lat)));
        }

        //longitude range [-180, 180]
        double lon = station.getLongitude();
        if (Double.isNaN(lon) || lon < -180 || lon > 180) {
            errorReporter.reportError(String.format("invalid longitude in station '%s': %s", station.getStationName(), Double.isNaN(lon) ? "NaN" : Double.toString(lon)));
        }
    }
}
