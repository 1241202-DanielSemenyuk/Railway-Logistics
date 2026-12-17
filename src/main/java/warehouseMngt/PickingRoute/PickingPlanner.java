package warehouseMngt.PickingRoute;

import model.AllocationRow;
import model.Coordinate;
import model.Trolley;

import java.util.*;

public class PickingPlanner {


    public static void planTheRoute(List<Trolley> trolleys){

        LinkedList<Coordinate> baysToVisit = new LinkedList<>();

        for (Trolley trolley : trolleys){

            List<AllocationRow> rows = trolley.getAllocationRows();

            for (AllocationRow row : rows){

                Coordinate c =row.getBox().getCoordinate();
                baysToVisit.add(c);

            }
        }

        DeterministicSweep ds = new DeterministicSweep(baysToVisit);
        KNearNeighbour knn = new KNearNeighbour(baysToVisit);

        ds.calculateRoute();
        knn.calculateRoute();

        System.out.println("###########################################");
        System.out.println("\tPicking Plan Route");
        System.out.println("###########################################");

        System.out.println("DETERMINISTIC SWEEP");
        ds.printRoute();

        System.out.println("Nearest Neighbour:");
        knn.printRoute();

    }
}
