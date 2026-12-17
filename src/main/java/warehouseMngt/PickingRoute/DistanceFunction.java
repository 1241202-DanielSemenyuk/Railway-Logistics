package warehouseMngt.PickingRoute;

import model.Coordinate;
import java.util.*;

/**
 * Utility class for calculating distances between coordinates.
 */
public class DistanceFunction {

    public static final int AISLE_DISTANCE = 3;
    public static final int WAREHOUSE_DISTANCE = 10;


    /**
     * Calculates the distance between two coordinates.
     * <p>
     * If the x-coordinates are equal, returns the absolute difference of y-coordinates.
     * Otherwise, returns a weighted distance using x difference and the sum of y-coordinates.
     *
     * @param start the starting coordinate
     * @param end   the ending coordinate
     * @return the calculated distance as an integer
     */
    public static int calculateDistance(Coordinate start, Coordinate end) {

        if(start.getWarehouseNum() != end.getWarehouseNum()){
            return Math.abs(start.getWarehouseNum()-end.getWarehouseNum()) * WAREHOUSE_DISTANCE;
        }

        if (start.getAisleNum() == end.getAisleNum()) return Math.abs(start.getBayNum() - end.getBayNum());
        return AISLE_DISTANCE * Math.abs(start.getAisleNum() - end.getAisleNum()) + start.getBayNum() + end.getBayNum();
    }

    /**
     * Sums the total distance of a route represented by a list of coordinates.
     * <p>
     * The distance is calculated sequentially from the first to the last coordinate in the list.
     *
     * @param route the list of coordinates representing the route
     * @return the total distance of the route
     */
    public static int sumTotalDistance(List<Coordinate> route) {
        int total = 0;
        int routeSize = route.size();
        for (int i = 1; i < routeSize; i++) {
            total += calculateDistance(route.get(i - 1), route.get(i));
        }
        return total;
    }
}
