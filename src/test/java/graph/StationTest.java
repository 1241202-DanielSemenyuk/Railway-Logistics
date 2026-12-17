package graph;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StationTest {

    /** First Station object created from the CSV data. */
    private static Station station1;
    private static int id1;
    private static String name1;
    private static double lat1;
    private static double lon1;
    private static double x1;
    private static double y1;

    /** Second Station object created from the CSV data. */
    private static Station station2;
    private static int id2;
    private static String name2;
    private static double lat2;
    private static double lon2;
    private static double x2;
    private static double y2;

    /**
     * Reads the first two data lines from the "stations.csv" file
     * and initializes the static variables before any test is run.
     *
     * @throws IOException if the file is not found or cannot be read.
     */
    @BeforeAll
    static void setup() throws IOException {
        // Assuming stations.csv is accessible in the working directory
        List<String> lines = Files.readAllLines(Paths.get("src/main/java/graph/stations.csv"));

        if (lines.size() < 3) {
            throw new IllegalStateException("stations.csv does not contain enough data (expected at least 2 data lines).");
        }


        // --- Data for Station 1 (index 1 in the list) ---
        String[] data1 = lines.get(1).split(",");
        id1 = Integer.parseInt(data1[0]);
        name1 = data1[1];
        lat1 = Double.parseDouble(data1[2]);
        lon1 = Double.parseDouble(data1[3]);
        x1 = Double.parseDouble(data1[4]);
        y1 = Double.parseDouble(data1[5]);
        station1 = new Station(id1, name1, lat1, lon1, x1, y1);

        // --- Data for Station 2 (index 2 in the list) ---
        String[] data2 = lines.get(2).split(",");
        id2 = Integer.parseInt(data2[0]);
        name2 = data2[1];
        lat2 = Double.parseDouble(data2[2]);
        lon2 = Double.parseDouble(data2[3]);
        x2 = Double.parseDouble(data2[4]);
        y2 = Double.parseDouble(data2[5]);
        station2 = new Station(id2, name2, lat2, lon2, x2, y2);
    }

    /**
     * Tests the constructor and all getter methods to ensure values are correctly stored and retrieved.
     */
    @Test
    void testConstructorAndGetters() {
        // Test Station 1 data
        assertEquals(id1, station1.getId(), "getId should return the correct ID for station1");
        assertEquals(name1, station1.getName(), "getName should return the correct name for station1");
        assertEquals(lat1, station1.getLat(), 0.00001, "getLat should return the correct latitude for station1");
        assertEquals(lon1, station1.getLon(), 0.00001, "getLon should return the correct longitude for station1");
        assertEquals(x1, station1.getX(), 0.00001, "getX should return the correct X coordinate for station1");
        assertEquals(y1, station1.getY(), 0.00001, "getY should return the correct Y coordinate for station1");

        // Test Station 2 data
        assertEquals(id2, station2.getId(), "getId should return the correct ID for station2");
        assertEquals(name2, station2.getName(), "getName should return the correct name for station2");
    }

    /**
     * Tests if a station is equal to itself (reflexivity).
     */
    @Test
    void testEquals_SameObject() {
        assertEquals(station1, station1, "A station should be equal to itself.");
    }

    /**
     * Tests if two stations are equal if they have the same ID, regardless of other attributes.
     */
    @Test
    void testEquals_IdenticalId() {
        // Create a copy with the same ID but different coordinates and name
        Station station1_copy = new Station(id1, "DIFFERENT NAME", 0.0, 0.0, 0.0, 0.0);
        assertEquals(station1, station1_copy, "Stations with the same ID must be equal.");
        assertEquals(station1_copy, station1, "Equality should be symmetric.");
    }

    /**
     * Tests inequality between two stations with different IDs (station1 vs station2).
     */
    @Test
    void testNotEquals_DifferentId() {
        assertNotEquals(station1, station2, "Stations with different IDs should not be equal.");
    }

    /**
     * Tests inequality against null and objects of different classes.
     */
    @Test
    void testNotEquals_NullAndDifferentClass() {
        assertNotEquals(station1, null, "A station should not be equal to null.");
        assertNotEquals(station1, new Object(), "A station should not be equal to an object of a different class.");
    }

    /**
     * Tests the hashCode() method, ensuring hash codes are consistent and equal for equal objects.
     */
    @Test
    void testHashCode() {
        // 1. Consistent hash code
        int hash1 = station1.hashCode();
        assertEquals(hash1, station1.hashCode(), "The hash code should be consistent.");

        // 2. Equal objects must have equal hash codes (based on ID)
        Station station1_copy = new Station(id1, "DIFFERENT NAME", 0.0, 0.0, 0.0, 0.0);
        assertEquals(station1.hashCode(), station1_copy.hashCode(), "Equal stations (same ID) must have equal hash codes.");

        // 3. Unequal objects should ideally have different hash codes
        assertNotEquals(station1.hashCode(), station2.hashCode(), "Different stations (different ID) should ideally have different hash codes.");
    }
}