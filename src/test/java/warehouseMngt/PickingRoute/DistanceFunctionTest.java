package warehouseMngt.PickingRoute;

import model.Coordinate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DistanceFunctionTest {

    @Test
    void calculateDistance_same_aisle() {

        Coordinate c1 = new Coordinate(1,5,1);
        Coordinate c2 = new Coordinate(5,5,1);

        int distance = DistanceFunction.calculateDistance(c1, c2);
        int expected = 4;
        assertEquals(distance, expected);
    }

    @Test
    void calculateDistance_different_aisle() {

        Coordinate c1 = new Coordinate(1,10,1);
        Coordinate c2 = new Coordinate(5,5,1);

        int distance = DistanceFunction.calculateDistance(c1, c2);
        int expected = 21;
        assertEquals(distance, expected);
    }

    @Test
    void calculateDistance_same_point() {

        Coordinate c1 = new Coordinate(1,1,1);
        Coordinate c2 = new Coordinate(1,1,1);

        int distance = DistanceFunction.calculateDistance(c1, c2);
        int expected = 0;
        assertEquals(distance, expected);
    }

}