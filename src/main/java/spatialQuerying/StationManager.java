package spatialQuerying;

import DTO.RadiusSearchResultDTO;
import Utilities.DistanceNameKey;
import model.RailwaySystem.RailwayException;
import spatialQuerying.trees.AVL;
import spatialQuerying.trees.KDTree.KDNode;
import spatialQuerying.trees.KDTree.KDTree;
import spatialQuerying.trees.KDTree.KDTreeBuilder;
import spatialQuerying.trees.Node;

import java.util.*;

import static Utilities.HaversineDistance.calculateHaversineDistance;
import static Utilities.HaversineDistance.convertDeltaToKm;

/**
 * Manages a collection of {@link SpatialStation} objects using multiple AVL trees,
 * each sorted according to a different geographic or classification criterion.
 *
 * <p>This class allows efficient retrieval of stations by longitude, latitude,
 * or time zone group using Comparators without dummy objects.</p>
 */
public final class StationManager {

    /** AVL tree storing Stations sorted by longitude. */
    private final AVL<SpatialStation> stationsByLongitude;

    /** AVL tree storing Stations sorted by latitude. */
    private final AVL<SpatialStation> stationsByLatitude;

    /** AVL tree storing Stations sorted by time zone group. */
    private final AVL<SpatialStation> stationsByTimeZoneGroup;

    /** AVL tree storing Stations sorted by country. */
    private final AVL<SpatialStation> stationsByCountry;

    private KDTree<SpatialStation> stationLocation;

    /**
     * Constructs a StationManager and initializes AVL trees.
     *
     * @param stations the list of stations to manage
     * @throws NullPointerException if the list or any station is null
     */
    public StationManager(List<SpatialStation> stations) {

        Comparator<SpatialStation> nameComparator = Comparator
                .comparing(SpatialStation::getStationName);

        Comparator<SpatialStation> countryComparator = Comparator
                .comparing(SpatialStation::getCountry).thenComparing(SpatialStation::getStationName);

        stations.sort(nameComparator);

        ArrayList<SpatialStation> stationsSortedByCountry = new ArrayList<>(stations);
        stationsSortedByCountry.sort(countryComparator);

        // Initialize AVLs with Comparators for Station objects
        this.stationsByLongitude = new AVL<>(Comparator.comparingDouble(SpatialStation::getLongitude));
        this.stationsByLatitude = new AVL<>(Comparator.comparingDouble(SpatialStation::getLatitude));
        this.stationsByTimeZoneGroup = new AVL<>(Comparator.comparing(SpatialStation::getTimeZoneGroup));
        this.stationsByCountry = new AVL<>(Comparator.comparing(SpatialStation::getCountry));

        for (SpatialStation station : stations) {
            stationsByLongitude.insert(station);
            stationsByLatitude.insert(station);
        }

        for (SpatialStation station : stationsSortedByCountry) {
            stationsByCountry.insert(station);
            stationsByTimeZoneGroup.insert(station);
        }
    }

    public void createTreeByLocation() {
        if (this.stationsByLatitude == null || this.stationsByLongitude == null) {
            throw new RailwayException("Cannot create the stations map, because the system" +
                    "does not have enough information about the positions");
        }

        List<SpatialStation> stationsLat = new ArrayList<>();
        stationsByLatitude.inOrder().forEach(stationsLat::add);

        List<SpatialStation> stationsLon = new ArrayList<>();
        stationsByLongitude.inOrder().forEach(stationsLon::add);

        KDTreeBuilder<SpatialStation> builder = new KDTreeBuilder<>();

        stationLocation = builder.build(stationsLat, stationsLon,
                SpatialStation::getLatitude, SpatialStation::getLongitude);
    }

    public AVL<SpatialStation> getStationsByLongitude() {
        return stationsByLongitude;
    }

    public AVL<SpatialStation> getStationsByLatitude() {
        return stationsByLatitude;
    }

    public AVL<SpatialStation> getStationsByTimeZoneGroup() {
        return stationsByTimeZoneGroup;
    }

    public AVL<SpatialStation> getStationsByCountry() {
        return stationsByCountry;
    }

    public Iterable<SpatialStation> getStationsSortedByLongitude() {
        return stationsByLongitude.inOrder();
    }

    public Iterable<SpatialStation> getStationsSortedByLatitude() {
        return stationsByLatitude.inOrder();
    }

    public Iterable<SpatialStation> getStationsSortedByTimeZoneGroup() {
        return stationsByTimeZoneGroup.inOrder();
    }

    public boolean hasStations() {
        return !stationsByLongitude.isEmpty();
    }

    public int getTotalStations() {
        return stationsByLongitude.size();
    }

    /**
     * Retrieves all stations at the given latitude without creating a dummy Station.
     */
    public List<SpatialStation> getStationsByLatitude(double latitude) {
        // Comparator: Object (the double latitude) vs Station
        Node<SpatialStation> node = stationsByLatitude.find(latitude,
                (latVal, stationObj) -> Double.compare((Double) latVal, ((SpatialStation) stationObj).getLatitude()));

        return node != null ? node.getValues() : new ArrayList<>();
    }

    /**
     * Retrieves all stations at the given longitude without creating a dummy Station.
     */
    public List<SpatialStation> getStationsByLongitude(double longitude) {
        Node<SpatialStation> node = stationsByLongitude.find(longitude,
                (lonVal, stationObj) -> Double.compare((Double) lonVal, ((SpatialStation) stationObj).getLongitude()));

        return node != null ? node.getValues() : new ArrayList<>();
    }

    /**
     * Retrieves all stations in a given time zone group without creating a dummy Station.
     */
    public List<SpatialStation> getStationsByTimeZoneGroup(String timeZoneGroup) {
        Node<SpatialStation> node = stationsByTimeZoneGroup.find(timeZoneGroup,
                (tzVal, stationObj) -> ((String) tzVal).compareTo(((SpatialStation) stationObj).getTimeZoneGroup()));

        return node != null ? node.getValues() : new ArrayList<>();
    }

    public List<SpatialStation> getStationsByCountry(String country) {
        Node<SpatialStation> node = stationsByTimeZoneGroup.find(country,
                (val, stationObj) -> ((String) val).compareTo(((SpatialStation) stationObj).getCountry()));

        return node != null ? node.getValues() : new ArrayList<>();
    }

    public List<SpatialStation> getStationsByTimeZoneGroupWindow(List<String> timeZoneGroups) {
        List<SpatialStation> result = new ArrayList<>();
        for (String tz : timeZoneGroups) {
            result.addAll(getStationsByTimeZoneGroup(tz));
        }
        return result;
    }

    public List<SpatialStation> getStationsByTimeZoneGroupAndCountry(String tzGroup, String country) {
        List<SpatialStation> tzStations = getStationsByTimeZoneGroup(tzGroup);
        List<SpatialStation> result = new ArrayList<>();
        for (SpatialStation station : tzStations) {
            if (station.getCountry().equals(country)) {
                result.add(station);
            }
        }
        return result;
    }

    public KDTree<SpatialStation> getStationByLocation() {
        return stationLocation;
    }

    public LinkedList<String> proximitySearch(int n, double latitude, double longitude, String timeZoneFilter) {
        if (stationLocation == null) return null;
        LinkedList<String> nearestNStations = new LinkedList<>();
        if (n == 0) {
            return nearestNStations;
        }
        KDNode<SpatialStation> root = stationLocation.getRoot();
        PriorityQueue<SpatialStation> bestN = new PriorityQueue<>(
                n,
                (a, b) -> {
                    double da = calculateHaversineDistance(a.getLatitude(), a.getLongitude(), latitude, longitude);
                    double db = calculateHaversineDistance(b.getLatitude(), b.getLongitude(), latitude, longitude);
                    return Double.compare(db, da);
                }
        );
        boolean xOrY = true; // if true means we are in x index (longitude)

        KDTree.findNearestNNeighbours(n, latitude, longitude, timeZoneFilter, bestN, xOrY, root);

        while (!bestN.isEmpty()) {
            nearestNStations.addFirst(bestN.poll().getStationName());
        }
        return nearestNStations;
    }

    public List<SpatialStation> searchByArea(double latMin, double latMax, double lonMin, double lonMax,
                                             Boolean isCity, Boolean isMainStation, String countryFilter) {

        if (stationLocation == null) return Collections.emptyList();

        List<SpatialStation> stations = new ArrayList<>();
        stationLocation.rangeSearch(latMin, latMax, lonMin, lonMax,
                true, // xOrY start at longitude
                stations);

        List<SpatialStation> filteredStations = new ArrayList<>();
        for (SpatialStation st : stations) {
            boolean valid = true;

            if (isCity != null && st.isCity() != isCity) valid = false;
            if (isMainStation != null && st.isMainStation() != isMainStation) valid = false;
            if (!"all".equalsIgnoreCase(countryFilter) && !st.getCountry().equalsIgnoreCase(countryFilter))
                valid = false;

            if (valid) filteredStations.add(st);
        }

        return filteredStations;
    }

    public RadiusSearchResultDTO radiusSearch(double centerLat, double centerLon, double radiusKm) {
        if (stationLocation == null || stationLocation.getRoot() == null) {
            throw new RailwayException("KD-Tree not built. Please build the KD-Tree first.");
        }
        if (radiusKm <= 0) {
            throw new RailwayException("Radius must be > 0.");
        }
        List<SpatialStation> inRange = new ArrayList<>();
        radiusSearchRecursive(stationLocation.getRoot(), centerLat, centerLon, radiusKm, false, inRange);

        if (inRange.isEmpty()) {
            // Fallback full scan
            for (SpatialStation s : stationsByLatitude.inOrder()) {
                if (coordsValid(s)) {
                    double d = calculateHaversineDistance(centerLat, centerLon, s.getLatitude(), s.getLongitude());
                    if (d <= radiusKm) inRange.add(s);
                }
            }
        }

        // Changed AVL<DistanceNameKey, String> to AVL<DistanceNameKey>
        // since DistanceNameKey contains the name and comparator logic
        AVL<DistanceNameKey> sorted = new AVL<>(
                Comparator.comparingDouble(DistanceNameKey::getDistanceKm)
                        .thenComparing(DistanceNameKey::getName, Comparator.reverseOrder())
        );
        Map<String, Integer> byCountry = new HashMap<>();
        Map<Boolean, Integer> byIsCity = new HashMap<>();

        for (SpatialStation s : inRange) {
            double d = calculateHaversineDistance(centerLat, centerLon, s.getLatitude(), s.getLongitude());
            // Inserting the DistanceNameKey directly as the element
            sorted.insert(new DistanceNameKey(d, s.getStationName()));
            byCountry.merge(s.getCountry(), 1, Integer::sum);
            byIsCity.merge(s.isCity(), 1, Integer::sum);
        }

        String complexity = "KD range ≈ O(log N + k) average, worst O(N); AVL build O(k log k).";
        return new RadiusSearchResultDTO(sorted, byCountry, byIsCity, complexity);
    }

    private boolean coordsValid(SpatialStation s) {
        return !Double.isNaN(s.getLatitude()) && !Double.isNaN(s.getLongitude());
    }

    private void radiusSearchRecursive(KDNode<SpatialStation> node,
                                       double cLat, double cLon,
                                       double rKm,
                                       boolean splitByLon,
                                       List<SpatialStation> out) {
        if (node == null) return;

        List<SpatialStation> bucket = node.getAllElements();
        if (bucket != null && !bucket.isEmpty()) {
            for (SpatialStation s : bucket) {
                double d = calculateHaversineDistance(cLat, cLon, s.getLatitude(), s.getLongitude());
                if (d <= rKm) out.add(s);
            }
        }

        if (bucket == null || bucket.isEmpty()) {
            radiusSearchRecursive(node.getLeft(), cLat, cLon, rKm, !splitByLon, out);
            radiusSearchRecursive(node.getRight(), cLat, cLon, rKm, !splitByLon, out);
            return;
        }

        SpatialStation pivot = bucket.get(0);
        if (!coordsValid(pivot)) {
            radiusSearchRecursive(node.getLeft(), cLat, cLon, rKm, !splitByLon, out);
            radiusSearchRecursive(node.getRight(), cLat, cLon, rKm, !splitByLon, out);
            return;
        }

        double planeCoord = splitByLon ? pivot.getLongitude() : pivot.getLatitude();
        double targetCoord = splitByLon ? cLon : cLat;
        double deltaDeg = targetCoord - planeCoord;
        double deltaKm = convertDeltaToKm(deltaDeg, splitByLon, pivot.getLatitude());

        KDNode<SpatialStation> near = deltaDeg < 0 ? node.getLeft() : node.getRight();
        KDNode<SpatialStation> far = deltaDeg < 0 ? node.getRight() : node.getLeft();

        radiusSearchRecursive(near, cLat, cLon, rKm, !splitByLon, out);

        if (Math.abs(deltaKm) <= rKm) {
            radiusSearchRecursive(far, cLat, cLon, rKm, !splitByLon, out);
        }
    }
}