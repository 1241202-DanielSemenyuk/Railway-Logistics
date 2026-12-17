package warehouseMngt.PickingRoute;

import model.*;
import java.util.*;

/**
 * Implements a picking route using the Nearest Neighbor algorithm.
 * <p>
 * The route is calculated by always moving to the closest unvisited bay (coordinate)
 * until all bays have been visited.
 */
public final class KNearNeighbour extends PickingRoute {

    /**
     * Constructs a KNearNeighbour picking route with the given list of bays to visit.
     *
     * @param bayList the list of bays (coordinates) to include in the route
     */
    public KNearNeighbour(List<Coordinate> bayList) {
        super(bayList);
    }

    /**
     * Calculates the picking route using the Nearest Neighbor heuristic.
     * <p>
     * Starts from the first bay in the list, repeatedly selects the closest unvisited bay,
     * adds it to the route, and marks it as visited, until all bays are included.
     *
     * @return a list of coordinates representing the calculated picking route
     */
    @Override
    public List<Coordinate> calculateRoute() {

        List<Coordinate> route = new LinkedList<>();
        Set<Coordinate> remaining = new HashSet<>(baysToVisit);

        // Start from the first element in baysToVisit
        Coordinate current = baysToVisit.iterator().next();
        route.add(current);
        remaining.remove(current);

        while (!remaining.isEmpty()) {
            Coordinate nearest = null;
            int minDist = Integer.MAX_VALUE;

            for (Coordinate c : remaining) {
                int dist = DistanceFunction.calculateDistance(current, c);
                if (dist < minDist) {
                    minDist = dist;
                    nearest = c;
                }
            }

            route.add(nearest);
            remaining.remove(nearest);
            current = nearest;
        }

        this.path = route;
        this.totalDistance = DistanceFunction.sumTotalDistance(route);

        return route;
    }
}
