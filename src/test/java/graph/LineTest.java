package graph;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LineTest {

    /** Data for the first example line from the CSV. */
    private static Line line1;
    private static double dist1;
    private static int capacity1;
    private static double cost1;

    /** Data for the second example line from the CSV. */
    private static Line line2;
    private static double dist2;
    private static int capacity2;
    private static double cost2;

    /**
     * Reads the first two data lines from the "lines.csv" file
     * and initializes the static variables before any test is run.
     *
     * @throws IOException if the file is not found or cannot be read.
     */
    @BeforeAll
    static void setup() throws IOException {
        List<String> lines = Files.readAllLines(Paths.get("src/main/java/graph/lines.csv"));

        if (lines.size() < 3) {
            throw new IllegalStateException("lines.csv does not contain enough data (expected at least 2 data lines).");
        }

        String[] data1 = lines.get(1).split(",");
        dist1 = Double.parseDouble(data1[2]);
        capacity1 = Integer.parseInt(data1[3]);
        cost1 = Double.parseDouble(data1[4]);
        line1 = new Line(dist1, capacity1, cost1);

        String[] data2 = lines.get(2).split(",");
        dist2 = Double.parseDouble(data2[2]);
        capacity2 = Integer.parseInt(data2[3]);
        cost2 = Double.parseDouble(data2[4]);
        line2 = new Line(dist2, capacity2, cost2);
    }

    /**
     * Tests the constructor and all getter methods.
     */
    @Test
    void testConstructorAndGetters() {
        assertEquals(dist1, line1.getDistance(), 0.00001, "getDistance should return the correct value for line1");
        assertEquals(capacity1, line1.getCapacity(), "getCapacity should return the correct value for line1");
        assertEquals(cost1, line1.getCost(), 0.00001, "getCost should return the correct value for line1");

        assertEquals(dist2, line2.getDistance(), 0.00001, "getDistance should return the correct value for line2");
        assertEquals(capacity2, line2.getCapacity(), "getCapacity should return the correct value for line2");
        assertEquals(cost2, line2.getCost(), 0.00001, "getCost should return the correct value for line2");
    }

    /**
     * Tests reflexivity
     */
    @Test
    void testEquals_SameObject() {
        assertEquals(line1, line1, "A line should be equal to itself.");
    }

    /**
     * Tests symmetry and transitivity
     */
    @Test
    void testEquals_IdenticalCopy() {
        Line line1_copy = new Line(dist1, capacity1, cost1);
        assertEquals(line1, line1_copy, "A line should be equal to a copy with the same values.");
        assertEquals(line1_copy, line1, "Equality should be symmetric.");
    }

    /**
     * Tests inequality between two lines with different values (line1 vs line2).
     */
    @Test
    void testNotEquals_DifferentLines() {
        assertNotEquals(line1, line2, "Line 1 and Line 2 with different data should not be equal.");
    }

    /**
     * Tests inequality when only the distance is different.
     */
    @Test
    void testNotEquals_DifferentDistance() {
        Line differentDist = new Line(dist1 * 2, capacity1, cost1);
        assertNotEquals(line1, differentDist, "Lines with different distances should not be equal.");
    }

    /**
     * Tests inequality when only the capacity is different.
     */
    @Test
    void testNotEquals_DifferentCapacity() {
        Line differentCapacity = new Line(dist1, capacity1 + 1, cost1);
        assertNotEquals(line1, differentCapacity, "Lines with different capacity should not be equal.");
    }

    /**
     * Tests inequality when only the cost is different.
     */
    @Test
    void testNotEquals_DifferentCost() {
        Line differentCost = new Line(dist1, capacity1, cost1 * 2);
        assertNotEquals(line1, differentCost, "Lines with different costs should not be equal.");
    }

    /**
     * Tests inequality against null and objects of different classes.
     */
    @Test
    void testNotEquals_NullAndDifferentClass() {
        assertNotEquals(line1, null, "A line should not be equal to null.");
        assertNotEquals(line1, new Object(), "A line should not be equal to an object of a different class.");
    }

    /**
     * Tests the hashCode() method.
     */
    @Test
    void testHashCode() {
        int hash1 = line1.hashCode();
        assertEquals(hash1, line1.hashCode(), "The hash code should be consistent.");

        Line line1_copy = new Line(dist1, capacity1, cost1);
        assertEquals(line1.hashCode(), line1_copy.hashCode(), "Equal lines must have equal hash codes.");

        assertNotEquals(line1.hashCode(), line2.hashCode(), "Different lines should ideally have different hash codes.");
    }
}