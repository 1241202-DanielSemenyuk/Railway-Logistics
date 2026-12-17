package warehouseMngt.PickingRoute;

import model.Coordinate;
import model.Warehouse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class KNearNeighbourTest {


    private List<Coordinate> coordinates;

    private final Coordinate c1 = new Coordinate(8,1,1);
    private final Coordinate c2 = new Coordinate(2,2,1);
    private final Coordinate c3 = new Coordinate(4,3,1);

    @BeforeEach
    void setUp() {
        coordinates = new ArrayList<>();

    }

    @Test
    void testSinglec() {
        Coordinate c = new Coordinate(1,3,5);
        coordinates.add(c);

        KNearNeighbour route = new KNearNeighbour(coordinates);
        List<Coordinate> result = route.calculateRoute();

        assertEquals(2, result.size());

        int expectedDistance = DistanceFunction.calculateDistance(c, new Coordinate(0,0,5));
        assertEquals(expectedDistance, route.totalDistance);
    }


    @Test
    void testNullcoordinatesList() {
        assertThrows(NullPointerException.class, () -> new KNearNeighbour(null).calculateRoute());
    }

    @Test
    void projectTest() {
        coordinates.add(c3);
        coordinates.add(c1);
        coordinates.add(c2);

        KNearNeighbour route = new KNearNeighbour(coordinates);
        List<Coordinate> result = route.calculateRoute();

        int sum = 35;
        assertEquals(sum, route.totalDistance);

        List<Coordinate> expected = List.of(new Coordinate(0,0,1),c2,c3,c1);

        assertEquals(expected, result);
    }
}
