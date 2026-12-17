package graph;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EdgeTest {

    /** First Edge object for testing. */
    private static Edge<Integer, Double> edge1;
    private static Integer vOrig1;
    private static Integer vDest1;
    private static Double weight1;

    /** Second Edge object for testing. */
    private static Edge<Integer, Double> edge2;
    private static Integer vOrig2;
    private static Integer vDest2;
    private static Double weight2;

    /**
     * Reads the first two data lines from the "lines.csv" file
     * and initializes the static variables before any test is run.
     * Uses Station IDs for vertices (V) and Cost for weights (E).
     *
     * @throws IOException if the file is not found or cannot be read.
     */
    @BeforeAll
    static void setup() throws IOException {
        List<String> lines = Files.readAllLines(Paths.get("src/main/java/graph/lines.csv"));

        if (lines.size() < 3) {
            throw new IllegalStateException("lines.csv does not contain enough data (expected at least 2 data lines).");
        }


        // --- Data for Edge 1 (index 1 in the list) ---
        String[] data1 = lines.get(1).split(",");
        vOrig1 = Integer.parseInt(data1[0]); // departure_stid
        vDest1 = Integer.parseInt(data1[1]); // arrival_stid
        weight1 = Double.parseDouble(data1[4]); // cost
        edge1 = new Edge<>(vOrig1, vDest1, weight1);

        // --- Data for Edge 2 (index 2 in the list) ---
        String[] data2 = lines.get(2).split(",");
        vOrig2 = Integer.parseInt(data2[0]); // departure_stid
        vDest2 = Integer.parseInt(data2[1]); // arrival_stid
        weight2 = Double.parseDouble(data2[4]); // cost
        edge2 = new Edge<>(vOrig2, vDest2, weight2);
    }

    /**
     * Tests the constructor and all getter methods to ensure values are correctly stored and retrieved.
     */
    @Test
    void testConstructorAndGetters() {
        assertEquals(vOrig1, edge1.getVOrig(), "getVOrig should return the correct origin vertex for edge1");
        assertEquals(vDest1, edge1.getVDest(), "getVDest should return the correct destination vertex for edge1");
        assertEquals(weight1, edge1.getWeight(), 0.00001, "getWeight should return the correct weight for edge1");

        assertEquals(vOrig2, edge2.getVOrig(), "getVOrig should return the correct origin vertex for edge2");
        assertEquals(vDest2, edge2.getVDest(), "getVDest should return the correct destination vertex for edge2");
        assertEquals(weight2, edge2.getWeight(), 0.00001, "getWeight should return the correct weight for edge2");
    }

    /**
     * Tests the format of the toString() method.
     */
    @Test
    void testToString() {
        String expected1 = String.format("Edge{from=%s, to=%s, weight=%s}", vOrig1, vDest1, weight1);
        String expected2 = String.format("Edge{from=%s, to=%s, weight=%s}", vOrig2, vDest2, weight2);

        assertEquals(expected1, edge1.toString(), "toString() format is incorrect for edge1");
        assertEquals(expected2, edge2.toString(), "toString() format is incorrect for edge2");
    }

    /**
     * Tests if an edge is equal to itself (reflexivity).
     */
    @Test
    void testEquals_SameObject() {
        assertEquals(edge1, edge1, "An edge should be equal to itself.");
    }

    /**
     * Tests if two edges are equal if they have the same origin and destination, regardless of weight.
     */
    @Test
    void testEquals_SameVerticesDifferentWeight() {
        // Create a copy with the same vertices but different weight
        Double fictionalWeight = 99.9;
        Edge<Integer, Double> edge1_copy = new Edge<>(vOrig1, vDest1, fictionalWeight);

        assertEquals(edge1, edge1_copy, "Edges with the same vertices but different weight must be equal.");
        assertEquals(edge1_copy, edge1, "Equality should be symmetric.");
    }

    /**
     * Tests inequality when the origin vertex is different.
     */
    @Test
    void testNotEquals_DifferentVOrig() {
        // Create an edge with a fictional, different origin ID
        Edge<Integer, Double> differentOrig = new Edge<>(vOrig1 + 10000, vDest1, weight1);
        assertNotEquals(edge1, differentOrig, "Edges with different origin vertices should not be equal.");
    }

    /**
     * Tests inequality when the destination vertex is different.
     */
    @Test
    void testNotEquals_DifferentVDest() {
        // Create an edge with a fictional, different destination ID
        Edge<Integer, Double> differentDest = new Edge<>(vOrig1, vDest1 + 10000, weight1);
        assertNotEquals(edge1, differentDest, "Edges with different destination vertices should not be equal.");
    }

    /**
     * Tests inequality between two completely different edges (edge1 vs edge2).
     */
    @Test
    void testNotEquals_DifferentEdge() {
        assertNotEquals(edge1, edge2, "Edge 1 and Edge 2 with different vertices should not be equal.");
    }

    /**
     * Tests inequality against null and objects of different classes.
     */
    @Test
    void testNotEquals_NullAndDifferentClass() {
        assertNotEquals(edge1, null, "An edge should not be equal to null.");
        assertNotEquals(edge1, new Object(), "An edge should not be equal to an object of a different class.");
    }

    /**
     * Tests the hashCode() method, ensuring hash codes are consistent and equal for equal objects.
     */
    @Test
    void testHashCode() {
        // 1. Consistent hash code
        int hash1 = edge1.hashCode();
        assertEquals(hash1, edge1.hashCode(), "The hash code should be consistent.");

        // 2. Equal objects must have equal hash codes (based only on vOrig and vDest)
        Edge<Integer, Double> edge1_copy = new Edge<>(vOrig1, vDest1, 999.9);
        assertEquals(edge1.hashCode(), edge1_copy.hashCode(), "Equal edges (same vertices) must have equal hash codes.");

        // 3. Unequal objects should ideally have different hash codes
        assertNotEquals(edge1.hashCode(), edge2.hashCode(), "Different edges (different vertices) should ideally have different hash codes.");
    }
}