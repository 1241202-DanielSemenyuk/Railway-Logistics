package Utilities;

public final class HaversineDistance {

    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double KM_PER_DEG_LAT = 111.32;

    /**
     * Calculates the Haversine distance between two points on the Earth.
     *
     * @param lat1 Latitude of point 1 in decimal degrees
     * @param lon1 Longitude of point 1 in decimal degrees
     * @param lat2 Latitude of point 2 in decimal degrees
     * @param lon2 Longitude of point 2 in decimal degrees
     * @return Distance between the two points in kilometers
     */
    public static double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);

        double a = Math.pow(Math.sin(dLat / 2), 2) +
                Math.pow(Math.sin(dLon / 2), 2) *
                        Math.cos(lat1) *
                        Math.cos(lat2);

        double c = 2 * Math.asin(Math.sqrt(a));
        return EARTH_RADIUS_KM * c;
    }

    private static double kmPerDegLon(double latitude) {
        return 111.32 * Math.cos(Math.toRadians(latitude));
    }

    /**
     * Converts a latitude or longitude degree difference into kilometers.
     *
     * @param delta   Difference in degrees along the chosen axis
     * @param isLon   True if delta is longitude difference; false if latitude
     * @param refLat  Reference latitude (needed for longitude conversion)
     * @return Perpendicular distance in kilometers
     */
    public static double convertDeltaToKm(double delta, boolean isLon, double refLat) {
        if (isLon) {
            return Math.abs(delta) * kmPerDegLon(refLat);
        } else {
            return Math.abs(delta) * KM_PER_DEG_LAT;
        }
    }
}
