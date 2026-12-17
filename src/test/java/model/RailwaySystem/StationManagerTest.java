package model.RailwaySystem;

import DTO.RadiusSearchResultDTO;
import Utilities.DistanceNameKey;
import Utilities.HaversineDistance;
import bootstrap.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.StationRepository;
import spatialQuerying.SpatialStation;
import spatialQuerying.StationManager;
import spatialQuerying.trees.KDTree.KDNode;
import spatialQuerying.trees.KDTree.KDTree;

import java.util.*;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

class StationManagerTest {

    private static List<SpatialStation> testStations;
    private StationManager stationManager;

    // Executa apenas UMA vez antes de todos os testes
    @BeforeAll
    static void setUpOnce() {
        Bootstrap bootstrap = new Bootstrap();
        bootstrap.loadData();
        testStations = StationRepository.getInstance().getAllStations();
    }

    @BeforeEach
    void setUp() {
        stationManager = new StationManager(testStations);
    }

    @Test
    void testStationsOrderedByLongitudeAscending() {
        List<SpatialStation> sorted = new ArrayList<>();
        stationManager.getStationsSortedByLongitude().forEach(sorted::add);

        for (int i = 1; i < sorted.size(); i++) {
            assertTrue(sorted.get(i - 1).getLongitude() <= sorted.get(i).getLongitude(),
                    "Stations should be sorted by ascending longitude");
        }
    }


    @Test
    void testStationsSortedByLongitude() {
        List<SpatialStation> stations = List.of(
                new SpatialStation("PT", "WET", "WET/GMT", "Lisbon Oriente", 38.767, -9.1, true, true, false),
                new SpatialStation("PT", "WET", "WET/GMT", "Lisbon Santa Apolónia", 38.767, -9.1, true, false, false),
                new SpatialStation("PT", "WET", "WET/GMT", "Porto Campanhã", 41.149, -8.610, true, true, false)
        );

        StationManager manager = new StationManager(new ArrayList<>(stations));

        List<SpatialStation> expected = new ArrayList<>(stations);
        expected.sort(Comparator.comparingDouble(SpatialStation::getLongitude)
                .thenComparing(SpatialStation::getStationName));

        Iterator<SpatialStation> it = manager.getStationsSortedByLongitude().iterator();
        for (SpatialStation exp : expected) {
            assertTrue(it.hasNext(), "AVL returned fewer elements than expected");
            SpatialStation actual = it.next();
            assertEquals(exp, actual, "Station does not match expected order");
        }
        assertFalse(it.hasNext(), "AVL returned more elements than expected");


    }

    @Test
    void testStationsWithSameLongitude() {
        // Duas estações com a mesma longitude
        List<SpatialStation> stations = List.of(
                new SpatialStation("PT", "WET", "WET/GMT", "Lisbon Oriente", 38.767, -9.1, true, true, false),
                new SpatialStation("PT", "WET", "WET/GMT", "Lisbon Santa Apolónia", 38.767, -9.1, true, false, false),
                new SpatialStation("PT", "WET", "WET/GMT", "Porto Campanhã", 41.149, -8.610, true, true, false)
        );
        StationManager manager = new StationManager(new ArrayList<>(stations));

        List<SpatialStation> expected = new ArrayList<>(stations);
        expected.sort(Comparator.comparingDouble(SpatialStation::getLongitude)
                .thenComparing(SpatialStation::getStationName));

        Iterator<SpatialStation> it = manager.getStationsSortedByLongitude().iterator();
        for (SpatialStation exp : expected) {
            assertTrue(it.hasNext(), "AVL returned fewer elements than expected");
            SpatialStation actual = it.next();
            assertEquals(exp, actual, "Station does not match expected order");
        }
        assertFalse(it.hasNext(), "AVL returned more elements than expected");
    }

    @Test
    void testStationsWithSameLatitude() {
        List<SpatialStation> stations = List.of(
                new SpatialStation("PT", "WET", "WET/GMT", "Lisbon Oriente", 38.767, -9.1, true, true, false),
                new SpatialStation("PT", "WET", "WET/GMT", "Lisbon Santa Apolónia", 38.767, -8.5, true, false, false),
                new SpatialStation("PT", "WET", "WET/GMT", "Porto Campanhã", 38.767, -8.610, true, true, false)
        );
        StationManager manager = new StationManager(new ArrayList<>(stations));

        List<SpatialStation> expected = new ArrayList<>(stations);
        expected.sort(Comparator.comparingDouble(SpatialStation::getLatitude)
                .thenComparing(SpatialStation::getStationName));

        Iterator<SpatialStation> it = manager.getStationsSortedByLatitude().iterator();
        for (SpatialStation exp : expected) {
            assertTrue(it.hasNext(), "AVL returned fewer elements than expected");
            SpatialStation actual = it.next();
            assertEquals(exp, actual, "Station does not match expected order by latitude");
        }
        assertFalse(it.hasNext(), "AVL returned more elements than expected");
    }

    @Test
    void testStationsWithSameLocationAndDifferentNames() {
        // Múltiplas estações no mesmo ponto
        List<SpatialStation> stations = List.of(
                new SpatialStation("PT", "WET", "WET/GMT", "Lisbon Oriente", 38.767, -9.1, true, true, false),
                new SpatialStation("PT", "WET", "WET/GMT", "Lisbon Santa Apolónia", 38.767, -9.1, true, false, false),
                new SpatialStation("PT", "WET", "WET/GMT", "Lisbon Central", 38.767, -9.1, true, true, false)
        );
        StationManager manager = new StationManager(new ArrayList<>(stations));

        List<SpatialStation> expected = new ArrayList<>(stations);
        expected.sort(Comparator.comparingDouble(SpatialStation::getLongitude)
                .thenComparing(SpatialStation::getStationName));

        Iterator<SpatialStation> it = manager.getStationsSortedByLongitude().iterator();
        for (SpatialStation exp : expected) {
            assertTrue(it.hasNext(), "AVL returned fewer elements than expected");
            SpatialStation actual = it.next();
            assertEquals(exp, actual, "Stations at same location should be sorted by name");
        }
        assertFalse(it.hasNext(), "AVL returned more elements than expected");
    }


    @Test
    void testEmptyStationManager() {
        StationManager manager = new StationManager(new ArrayList<>());
        assertFalse(manager.hasStations(), "Manager should report no stations");
        assertEquals(0, manager.getTotalStations(), "Total stations should be 0");
        assertFalse(manager.getStationsSortedByLongitude().iterator().hasNext());
        assertFalse(manager.getStationsSortedByLatitude().iterator().hasNext());
    }

    @Test
    void testGetBySameLongitude() {

        double longitude = -9.122271;

        List<SpatialStation> stations = stationManager.getStationsByLongitude(longitude);

        SpatialStation s2 = new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa", 38.71387, -9.122271, true, false, false);
        SpatialStation s1 = new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Oriente", 38.71387, -9.122271, false, false, false);
        SpatialStation s3 = new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Santa Apolonia", 38.71387, -9.122271, false, true, false);

        List<SpatialStation> expected = new ArrayList<>();

        expected.add(s2);
        expected.add(s1);
        expected.add(s3);

        assertEquals(expected, stations);


    }

    @Test
    void testGetBySameLatitude() {

        double longitude = 38.71387;

        List<SpatialStation> stations = stationManager.getStationsByLatitude(longitude);

        SpatialStation s2 = new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa", 38.71387, -9.122271, true, false, false);
        SpatialStation s1 = new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Oriente", 38.71387, -9.122271, false, false, false);
        SpatialStation s3 = new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Santa Apolonia", 38.71387, -9.122271, false, true, false);

        List<SpatialStation> expected = new ArrayList<>();

        expected.add(s2);
        expected.add(s1);
        expected.add(s3);

        assertEquals(expected, stations);


    }

    @Test
    void testGetBySameTimeZoneGroup() {

        List<SpatialStation> stations = new ArrayList<>();

        // WET/GMT time zone
        stations.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Oriente", 38.71387, -9.122271, false, false, false));
        stations.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa", 38.71387, -9.122271, true, false, false));
        stations.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Santa Apolonia", 38.71387, -9.122271, false, true, false));

        // CET/CEST time zone
        stations.add(new SpatialStation("ES", "('Europe/Madrid',)", "CET/CEST", "Madrid Atocha", 40.40677, -3.69369, false, true, false));
        stations.add(new SpatialStation("IT", "('Europe/Rome',)", "CET/CEST", "Roma Termini", 41.90136, 12.50078, true, false, false));

        // EET time zone
        stations.add(new SpatialStation("GR", "('Europe/Athens',)", "EET", "Athens Central", 37.97553, 23.73632, true, false, false));

        StationManager stationManager1 = new StationManager(stations);


        String timeZoneGroup = "WET/GMT";

        List<SpatialStation> expected = new ArrayList<>();
        expected.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa", 38.71387, -9.122271, true, false, false));
        expected.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Oriente", 38.71387, -9.122271, false, false, false));
        expected.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Santa Apolonia", 38.71387, -9.122271, false, true, false));

        List<SpatialStation> actual = stationManager1.getStationsByTimeZoneGroup(timeZoneGroup);

        assertEquals(expected, actual);


    }

    @Test
    void testGetBySameTimeZoneGroupWindow() {

        List<SpatialStation> stations = new ArrayList<>();

        // WET/GMT time zone
        stations.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Oriente", 38.71387, -9.122271, false, false, false));
        stations.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa", 38.71387, -9.122271, true, false, false));
        stations.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Santa Apolonia", 38.71387, -9.122271, false, true, false));

        // CET/CEST time zone
        stations.add(new SpatialStation("ES", "('Europe/Madrid',)", "CET/CEST", "Madrid Atocha", 40.40677, -3.69369, false, true, false));
        stations.add(new SpatialStation("IT", "('Europe/Rome',)", "CET/CEST", "Roma Termini", 41.90136, 12.50078, true, false, false));

        // EET time zone
        stations.add(new SpatialStation("GR", "('Europe/Athens',)", "EET", "Athens Central", 37.97553, 23.73632, true, false, false));

        StationManager stationManager1 = new StationManager(stations);


        List<String> timeZoneGroups = new ArrayList<>();
        timeZoneGroups.add("WET/GMT");
        timeZoneGroups.add("CET/CEST");

        List<SpatialStation> expected = new ArrayList<>();
        expected.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa", 38.71387, -9.122271, true, false, false));
        expected.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Oriente", 38.71387, -9.122271, false, false, false));
        expected.add(new SpatialStation("PT", "('Europe/Lisbon',)", "WET/GMT", "Lisboa Santa Apolonia", 38.71387, -9.122271, false, true, false));

        expected.add(new SpatialStation("ES", "('Europe/Madrid',)", "CET/CEST", "Madrid Atocha", 40.40677, -3.69369, false, true, false));
        expected.add(new SpatialStation("IT", "('Europe/Rome',)", "CET/CEST", "Roma Termini", 41.90136, 12.50078, true, false, false));

        List<SpatialStation> actual = stationManager1.getStationsByTimeZoneGroupWindow(timeZoneGroups);

        assertEquals(expected, actual);


    }

    @Test
    void testGetBySameTimeZoneGroupAndCountry() {

        List<SpatialStation> stations = new ArrayList<>();


        // CET/CEST time zone
        stations.add(new SpatialStation("ES", "('Europe/Madrid',)", "CET/CEST", "Madrid Atocha", 40.40677, -3.69369, false, true, false));
        stations.add(new SpatialStation("IT", "('Europe/Rome',)", "CET/CEST", "Roma Termini", 41.90136, 12.50078, true, false, false));


        StationManager stationManager1 = new StationManager(stations);


        String timeZone = "CET/CEST";
        String country = "IT";

        List<SpatialStation> expected = new ArrayList<>();
        expected.add(new SpatialStation("IT", "('Europe/Rome',)", "CET/CEST", "Roma Termini", 41.90136, 12.50078, true, false, false));

        List<SpatialStation> actual = stationManager1.getStationsByTimeZoneGroupAndCountry(timeZone, country);

        assertEquals(expected, actual);


    }

    @Test
    void testCreateTreeByLocationBuildsKDTreeCorrectly() {

        List<SpatialStation> stations = List.of(
                new SpatialStation("PT", "WET", "WET/GMT", "Lisbon Oriente", 38.767, -9.1, true, true, false),
                new SpatialStation("PT", "WET", "WET/GMT", "Porto Campanhã", 41.149, -8.610, true, true, false),
                new SpatialStation("PT", "WET", "WET/GMT", "Lisbon Santa Apolónia", 38.767, -9.1, true, false, false)
        );

        StationManager manager = new StationManager(new ArrayList<>(stations));

        manager.createTreeByLocation();

        assertNotNull(manager.getStationByLocation(), "KDTree should not be null after creation");

        KDTree<SpatialStation> tree = manager.getStationByLocation();
        assertEquals(2, tree.getSize(), "All stations should be in the KDTree");
        assertEquals(1, tree.getHeight());

    }

    @Test
    void testKDTreeBuildsCorrectlyWithDuplicatesAndMedianSelection() {

        List<SpatialStation> stations = List.of(
                new SpatialStation("PT", "WET", "WET/GMT", "A", 10.0, 10.0, true, false, false),
                new SpatialStation("PT", "WET", "WET/GMT", "B", 20.0, 5.0, true, false, false),
                new SpatialStation("PT", "WET", "WET/GMT", "C", 15.0, 30.0, true, false, false),
                new SpatialStation("PT", "WET", "WET/GMT", "D", 20.0, 5.0, true, false, false), // duplicado (lat,long)
                new SpatialStation("PT", "WET", "WET/GMT", "E", 40.0, 50.0, true, false, false)
        );

        StationManager manager = new StationManager(new ArrayList<>(stations));

        // constrói KDTree
        manager.createTreeByLocation();
        KDTree<SpatialStation> tree = manager.getStationByLocation();

        assertNotNull(tree, "KDTree should not be null after creation");

        KDNode<SpatialStation> root = tree.getRoot();
        assertNotNull(root, "Root node should exist");

        // Root: deve conter as duas estações com lat=20.0/long=5.0 ordenadas
        List<SpatialStation> rootPoints = root.getAllElements();
        assertEquals(2, rootPoints.size(), "Root node must contain duplicates");
        assertEquals("B", rootPoints.get(0).getStationName());
        assertEquals("D", rootPoints.get(1).getStationName());

        // LEFT child (lat < 20) → "C"
        KDNode<SpatialStation> left = root.getLeft();
        assertNotNull(left, "Left subtree should exist");
        assertEquals("C", left.getAllElements().get(0).getStationName());

        // RIGHT child (lat > 20) → median = "E"
        KDNode<SpatialStation> right = root.getRight();
        assertNotNull(right, "Right subtree should exist");
        assertEquals("E", right.getAllElements().get(0).getStationName());

        // RIGHT-LEFT child → "A"
        KDNode<SpatialStation> rightLeft = left.getLeft();
        assertNotNull(rightLeft, "Right-left subtree should exist");
        assertEquals("A", rightLeft.getAllElements().get(0).getStationName());

        // ROOT height should be 2 (root -> right -> left)
        assertEquals(2, tree.getHeight(), "KDTree height should be 2");
    }

    @Test
    void testProximitySearchReturnsCorrectNumberOfStations() {
        stationManager.createTreeByLocation();

        List<String> nearest = stationManager.proximitySearch(2, 38.767, -9.1, "None");
        assertEquals(2, nearest.size(), "Should return exactly 2 nearest stations");
    }

    @Test
    void testProximitySearchRespectsTimeZoneFilter() {
        stationManager.createTreeByLocation();

        List<String> filtered = stationManager.proximitySearch(5, 38.767, -9.1, "CET/CEST");
        // All returned stations must have CET/CEST time zone
        filtered.forEach(name -> {
            boolean found = stationManager.getStationsByTimeZoneGroup("CET/CEST")
                    .stream()
                    .anyMatch(st -> st.getStationName().equals(name));
            assertTrue(found, "Returned station must match CET/CEST filter");
        });
    }

    @Test
    void testProximitySearchNEqualsAvailableStations() {
        stationManager.createTreeByLocation();

        int totalStations = stationManager.getTotalStations();
        List<String> nearest = stationManager.proximitySearch(totalStations, 38.767, -9.1, "None");
        assertEquals(totalStations, nearest.size(), "Should return all stations if n exceeds total stations");
    }

    @Test
    void testProximitySearchWithoutFilter() {
        stationManager.createTreeByLocation();

        double queryLat = 38.767;
        double queryLon = -9.1;
        int n = 5;
        String timeZoneFilter = "None";

        List<String> nearest = stationManager.proximitySearch(n, queryLat, queryLon, timeZoneFilter);

        assertTrue(nearest.size() <= n, "Should return at most " + n + " stations");


        double previousDistance = -1.0;
        for (String stationName : nearest) {
            SpatialStation st = StreamSupport.stream(stationManager.getStationsSortedByLongitude().spliterator(), false)
                    .filter(s -> s.getStationName().equals(stationName))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Station not found: " + stationName));

            double distance = HaversineDistance.calculateHaversineDistance(
                    st.getLatitude(), st.getLongitude(), queryLat, queryLon);

            if (previousDistance >= 0) {
                assertTrue(distance >= previousDistance,
                        "Stations must be sorted by ascending distance");
            }
            previousDistance = distance;
        }
    }

    @Test
    void testProximitySearchWithNoStationsReturnsEmptyList() {
        StationManager emptyManager = new StationManager(new ArrayList<>());
        emptyManager.createTreeByLocation();

        List<String> nearest = emptyManager.proximitySearch(3, 38.0, -9.0, "None");
        assertTrue(nearest.isEmpty(), "Proximity search should return empty list when no stations exist");
    }

    @Test
    void testProximitySearchWithZeroNReturnsEmptyList() {
        stationManager.createTreeByLocation();

        List<String> nearest = stationManager.proximitySearch(0, 38.767, -9.1, "None");
        assertTrue(nearest.isEmpty(), "Should return empty list if n is 0");
    }

    @Test
    void testSearchByAreaReturnsSomeStations() {
        stationManager.createTreeByLocation();

        List<SpatialStation> result = stationManager.searchByArea(38.0, 42.0, -10.0, -8.0, null, null, "all");
        assertFalse(result.isEmpty(), "Should return some stations inside the rectangle");
    }

    @Test
    void testSearchByAreaCityFilter() {
        stationManager.createTreeByLocation();

        List<SpatialStation> result = stationManager.searchByArea(38.0, 42.0, -10.0, -8.0, true, null, "all");
        for (SpatialStation st : result) {
            assertTrue(st.isCity(), "All stations must be cities");
        }
    }

    @Test
    void testSearchByAreaMainStationFilter() {
        stationManager.createTreeByLocation();

        List<SpatialStation> result = stationManager.searchByArea(38.0, 42.0, -10.0, -8.0, null, true, "all");
        for (SpatialStation st : result) {
            assertTrue(st.isMainStation(), "All stations must be main stations");
        }
    }

    @Test
    void testSearchByAreaCityAndMainStationFalse() {
        stationManager.createTreeByLocation();

        List<SpatialStation> result = stationManager.searchByArea(37.8, 42.0, 8.0, 16.0, false, false, "IT");
        for (SpatialStation st : result) {
            assertFalse(st.isCity(), "All stations must NOT be cities");
            assertFalse(st.isMainStation(), "All stations must NOT be main stations");
            assertEquals("IT", st.getCountry(), "All stations must be in Italy");
        }
    }

    @Test
    void testSearchByAreaCityFilterWithCountry() {
        stationManager.createTreeByLocation();

        List<SpatialStation> result = stationManager.searchByArea(37.8, 38.0, 13.0, 13.5, true, false, "IT");

        for (SpatialStation st : result) {
            assertTrue(st.isCity(), "All stations must be cities");
            assertFalse(st.isMainStation(), "All stations must NOT be main stations");
            assertEquals("IT", st.getCountry(), "All stations must be in Italy");
        }
    }

    @Test
    void testSearchByAreaMainStationFilterWithCountry() {
        stationManager.createTreeByLocation();

        List<SpatialStation> result = stationManager.searchByArea(37.8, 39.5, 13.0, 16.0, false, true, "IT");

        for (SpatialStation st : result) {
            assertFalse(st.isCity(), "All stations must NOT be cities");
            assertTrue(st.isMainStation(), "All stations must be main stations");
            assertEquals("IT", st.getCountry(), "All stations must be in Italy");
        }
    }

    @Test
    void testSearchByAreaEmptyResult() {
        stationManager.createTreeByLocation();

        List<SpatialStation> result = stationManager.searchByArea(50.0, 51.0, 0.0, 1.0, false, false, "IT");

        assertTrue(result.isEmpty(), "Should return empty list when no stations match");
    }

    @Test
    void testSearchByAreaMultipleFiltersNoMatch() {
        stationManager.createTreeByLocation();

        List<SpatialStation> result = stationManager.searchByArea(37.0, 46.0, 8.0, 17.0, true, true, "IT");

        assertTrue(result.isEmpty(), "Should return empty list when no station can satisfy both filters");
    }

    @Test
    void testRadiusSearchReturnStationsWithinRadius() {
        stationManager.createTreeByLocation();

        double centerLat = 41.148823;
        double centerLon = -8.584932;
        double radiusKm = 30.0;

        RadiusSearchResultDTO result = stationManager.radiusSearch(centerLat, centerLon, radiusKm);

        assertNotNull(result, "Result should not be null");

        List<String> stations = new ArrayList<>();
        result.getSorted().inOrder().forEach(k -> stations.add(k.getName()));
        assertFalse(stations.isEmpty(), "Should find stations within 30km of Porto");

        for (String stationName : stations) {
            SpatialStation st = findStationByName(stationName);
            double distance = HaversineDistance.calculateHaversineDistance(
                    centerLat, centerLon, st.getLatitude(), st.getLongitude());
            assertTrue(distance <= radiusKm, "Station " + stationName + " at " + distance + "km exceeds radius " + radiusKm);

        }
    }

    // helper method
    private SpatialStation findStationByName(String name) {
        for (SpatialStation st : stationManager.getStationsSortedByLongitude()) {
            if (st.getStationName().equals(name)) {
                return st;
            }
        }
        throw new AssertionError("Station not found: " + name);
    }

    @Test
    void testRadiusSearchOrderedByDistance() {
        stationManager.createTreeByLocation();

        double centerLat = 38.71387;
        double centerLon = -9.122271;
        double radiusKm = 50.0;

        RadiusSearchResultDTO result = stationManager.radiusSearch(centerLat, centerLon, radiusKm);

        List<String> stations = new ArrayList<>();
        result.getSorted().inOrder().forEach(k -> stations.add(k.getName()));        double previousDistance = -1.0;
        for (String stationName : stations) {
            SpatialStation st = findStationByName(stationName);
            double distance = HaversineDistance.calculateHaversineDistance(
                    centerLat, centerLon, st.getLatitude(), st.getLongitude()
            );

            assertTrue(distance >= previousDistance,
                    "Stations must be sorted by distance: " + distance + " < " + previousDistance);
            previousDistance = distance;
        }
    }

    @Test
    void testRadiusSearchStationsAtSameDistanceOrderedByNameDescending() {
        // Create stations with same distance but different names
        List<SpatialStation> stations = List.of(
                new SpatialStation("PT", "WET", "WET/GMT", "Airport", 38.71387, -9.122271, false, false, true),
                new SpatialStation("PT", "WET", "WET/GMT", "Central", 38.71387, -9.122271, true, false, false),
                new SpatialStation("PT", "WET", "WET/GMT", "Beach", 38.71387, -9.122271, false, false, false)
        );

        StationManager manager = new StationManager(new ArrayList<>(stations));
        manager.createTreeByLocation();

        RadiusSearchResultDTO result = manager.radiusSearch(38.71387, -9.122271, 10.0);

        List<String> names = new ArrayList<>();

        result.getSorted().inOrder().forEach(k -> names.add(k.getName()));


        assertEquals("Central", names.get(0));
        assertEquals("Beach", names.get(1));
        assertEquals("Airport", names.get(2));

    }

    @Test
    void testRadiusSearchCountsByCountry() {
        stationManager.createTreeByLocation();

        RadiusSearchResultDTO result = stationManager.radiusSearch(41.148823, -8.584932, 50.0);

        Map<String, Integer> byCountry = result.getByCountry();
        assertNotNull(byCountry, "Country summary should not be null");

        // Verify counts match actual stations
        int totalFromMap = byCountry.values().stream().mapToInt(Integer::intValue).sum();
        int totalStations = 0;
        for (DistanceNameKey ignored : result.getSorted().inOrder()) {
            totalStations++;
        }

        assertEquals(totalStations, totalFromMap, "Country counts must match total stations");
    }

    @Test
    void testRadiusSearchThrowsExceptionWhenKDTreeNotBuilt() {
        StationManager manager = new StationManager(new ArrayList<>(testStations));

        RailwayException exception = assertThrows(RailwayException.class,
                () -> manager.radiusSearch(38.0, -9.0, 10.0)
        );

        assertTrue(exception.getMessage().contains("KD-Tree not built"));
    }

    @Test
    void testRadiusSearchThrowsExceptionForNegativeRadius() {
        stationManager.createTreeByLocation();

        RailwayException exception = assertThrows(RailwayException.class,
                () -> stationManager.radiusSearch(38.0, -9.0, -10.0)
        );

        assertTrue(exception.getMessage().contains("Radius must be > 0"));
    }

    @Test
    void testRadiusSearchThrowsExceptionForZeroRadius() {
        stationManager.createTreeByLocation();

        RailwayException exception = assertThrows(RailwayException.class,
                () -> stationManager.radiusSearch(38.0, -9.0, 0.0)
        );

        assertTrue(exception.getMessage().contains("Radius must be > 0"));
    }

    @Test
    void testRadiusSearchVerySmallRadiusReturnsOnlyNearestStation() {
        stationManager.createTreeByLocation();

        // Use exact coordinates of Porto Campanha
        double centerLat = 41.148823;
        double centerLon = -8.584932;
        double radiusKm = 0.1; // 100 meters

        RadiusSearchResultDTO result = stationManager.radiusSearch(centerLat, centerLon, radiusKm);

        assertFalse(result.getSorted().isEmpty(), "Should find at least one station");

        // First station should be extremely close
        Iterator<DistanceNameKey> it = result.getSorted().inOrder().iterator();
        if (it.hasNext()) {
            String firstStation = it.next().getName();
            SpatialStation st = findStationByName(firstStation);
            double distance = HaversineDistance.calculateHaversineDistance(
                    centerLat, centerLon, st.getLatitude(), st.getLongitude()
            );
            assertTrue(distance <= radiusKm, "First station must be within radius");
        }
    }

    @Test
    void testRadiusSearchVeryLargeRadiusReturnsAllStations() {
        stationManager.createTreeByLocation();

        double radiusKm = 10000.0; // 10,000 km - covers all of Europe

        RadiusSearchResultDTO result = stationManager.radiusSearch(50.0, 10.0, radiusKm);

        int totalStations = stationManager.getTotalStations();
        int foundStations = 0;
        for (DistanceNameKey ignored : result.getSorted().inOrder()) {
            foundStations++;
        }

        // Should find most or all stations (some may have invalid coordinates)
        assertTrue(foundStations >= totalStations * 0.9,
                "Large radius should find most stations");
    }

    @Test
    void testRadiusSearchEmptyResultWhenNoStationsInRadius() {
        stationManager.createTreeByLocation();

        // Remote ocean coordinates
        double centerLat = 0.0;
        double centerLon = -30.0;
        double radiusKm = 10.0;

        RadiusSearchResultDTO result = stationManager.radiusSearch(centerLat, centerLon, radiusKm);

        assertTrue(result.getSorted().isEmpty(),
                "Should return empty result when no stations in radius");
        assertTrue(result.getByCountry().isEmpty(), "Country map should be empty");
        assertTrue(result.getByIsCity().isEmpty(), "IsCity map should be empty");
    }
}