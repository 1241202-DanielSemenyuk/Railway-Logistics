package warehouseMngt.PickingRoute;

import model.*;

import java.util.*;

/**
 * The {@code PickingRoute} class represents an abstract model for defining
 * a picking route within a warehouse environment.
 * Subclasses must implement a concrete route calculation strategy through
 * the {@link #calculateRoute()} method.
 * Each route keeps track of:
 *      The path of coordinates to be followed ({@link #path}).
 *      The total distance traveled ({@link #totalDistance}). 
 *      A mapping between each {@link Coordinate} and its corresponding {@link Bay} ).
 *      The list of coordinates of bays that need to be visited ({@link #baysToVisit}). 
 */
public abstract class PickingRoute {

    /** The ordered list of coordinates representing the full picking path. */
    protected List<Coordinate> path;

    /** The total distance of the route, computed after route calculation. */
    protected int totalDistance;

    /** The list of coordinates of bays that must be visited. */
    protected HashSet<Coordinate> baysToVisit;

    /**
     * Constructs a new {@code PickingRoute} for a given list of bays.
     * <p>
     * Initializes the route data structures and prepares the internal mapping
     * between coordinates and bays.
     *
     * @param bayList the list of {@link Bay} objects to include in the route
     */
    public PickingRoute(List<Coordinate> bayList) {
        totalDistance = 0;
        path = new LinkedList<>();
        baysToVisit = new HashSet<>();
        setUp(bayList);
    }

    /**
     * Initializes the internal data structures with the provided list of bays.
     * This method:
     *      Extracts coordinates from each bay.
     *      Stores a mapping between each coordinate and its corresponding bay. 
     *      Adds the coordinate to the list of bays to visit.*
     */
    private void setUp(List<Coordinate> bayList) {

        if (bayList.isEmpty()) {
            throw new IllegalArgumentException("baysToVisit is empty");
        }

        Coordinate lastCoordinate = createEntranceCoordinate(bayList.get(0));
        baysToVisit.add(lastCoordinate);
        for (Coordinate c : bayList) {

           baysToVisit.add(c);

           if(lastCoordinate.getWarehouseNum() != c.getWarehouseNum()){
              lastCoordinate = createEntranceCoordinate(c);
              baysToVisit.add(lastCoordinate);
           }else{
               lastCoordinate = c;
           }

        }

    }

    private Coordinate createEntranceCoordinate(Coordinate coordinate){
        return new Coordinate(0,0,coordinate.getWarehouseNum());
    }

    /**
     * Returns the ordered list of coordinates representing the full path of the route.
     *
     * @return the list of coordinates that form the path
     */
    public List<Coordinate> getPath() {
        return path;
    }

    /**
     * Returns the total distance of the calculated route.
     *
     * @return the total distance in appropriate units
     */
    public double getTotalDistance() {
        return totalDistance;
    }

    /**
     * Calculates the picking route according to a specific strategy.
     * <p>
     * Implementations of this method must define how the route
     * between bays is determined.
     *
     * @return the list of coordinates representing the calculated route
     */
    public abstract List<Coordinate> calculateRoute();


    public void printRoute(){

        for(Coordinate c : getPath()){

            System.out.println(c);

        }

        System.out.println("Route Distance: "+ totalDistance);

        System.out.println();


    }
}
