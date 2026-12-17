package warehouseMngt.PickingRoute;

import Utilities.Sort;
import model.*;

import java.util.*;

/**
 * {@code DeterministicSweep} is a concrete implementation of {@link PickingRoute}
 * that generates a deterministic route for visiting a list of {@link Bay}s in a warehouse.
 * <p>
 * The algorithm follows a simple strategy:
 * <ul>
 *     <li>Starts the route from the warehouse entrance.</li>
 *     <li>Adds all bays that need to be visited.</li>
 *     <li>Sorts the coordinates in their natural order.</li>
 *     <li>Computes the total distance of the route.</li>
 * </ul>
 * <p>
 * This approach assumes that the {@link Coordinate} class implements {@link Comparable}
 * so that the sorting order is deterministic and consistent.
 */
public final class DeterministicSweep extends PickingRoute {

    /**
     * Constructs a new {@code DeterministicSweep} route with the given list of bays to visit.
     *
     * @param bayList the list of {@link Bay} objects that must be included in the route
     */
    public DeterministicSweep(List<Coordinate> bayList) {
        super(bayList);
    }

    /**
     * Calculates a deterministic route through all bays to visit, starting at the warehouse entrance.
     * <p>
     * The resulting route includes:
     * <ul>
     *     <li>The warehouse entrance as the first coordinate.</li>
     *     <li>All bay coordinates, sorted in ascending order.</li>
     * </ul>
     * The total route distance is also computed and stored in {@link #totalDistance}.
     *
     * @return a list of {@link Coordinate} objects representing the ordered route
     */
    @Override
    public List<Coordinate> calculateRoute() {

        List<Coordinate> route = new ArrayList<>(baysToVisit);

        Sort.mergeSort(route,0, route.size());

        this.totalDistance = DistanceFunction.sumTotalDistance(route);
        this.path = new LinkedList<>(route);
        return route;
    }


}
