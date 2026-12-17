package warehouseMngt.PickingRoute;

import model.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;

import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class DeterministicSweepTest {

    private List<Coordinate> coordinates;

    private final Coordinate c1 = new Coordinate(2,2,1);
    private final Coordinate c2 = new Coordinate(8,1,1);
    private final Coordinate c3 = new Coordinate(4,3,1);

    @BeforeEach
    void setUp() {
        coordinates = new ArrayList<>();

    }

    @Test
    void testSingleBay() {
        Coordinate c1 = new Coordinate(1,2,1);
        coordinates.add(c1);

        DeterministicSweep route = new DeterministicSweep(coordinates);
        List<Coordinate> result = route.calculateRoute();

        assertEquals(2, result.size());

        int expectedDistance = DistanceFunction.calculateDistance(new Coordinate(0,0,1),c1);
        assertEquals(expectedDistance, route.totalDistance);
    }
        @Test
    void projectTest(){
        
        List<Coordinate> coordinates = new ArrayList<>();
        coordinates.add(c2);
        coordinates.add(c3);
        coordinates.add(c1);
        coordinates.add(c3);

        int expected = 33;

        List<Coordinate> expectedRoute = List.of(new Coordinate(0,0,1),c2,c1,c3);

        DeterministicSweep route = new DeterministicSweep(coordinates);
        List<Coordinate> result = route.calculateRoute();

        Assertions.assertEquals(expectedRoute, result);
        Assertions.assertEquals(expected, route.totalDistance);
    }
}