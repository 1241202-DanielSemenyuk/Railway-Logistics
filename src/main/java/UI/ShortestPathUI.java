package UI;

import Controller.ShortestPathController;
import Utilities.Utility;

import java.util.Iterator;
import java.util.Map;

public class ShortestPathUI implements Runnable {

    public final ShortestPathController controller;

    private int originId;
    private int destinationId;

    public ShortestPathUI() {
        this.controller = new ShortestPathController();
    }

    @Override
    public void run() {
        requestData();
        submitData();
    }

    // Request origin and destination station IDs
    public void requestData() {
        originId = requestStationId("origin");
        destinationId = requestStationId("destination");
    }


    public void submitData() {
        Map<String, Double> pathMap = controller.getShortestPath(originId, destinationId);

        if (pathMap == null || pathMap.isEmpty()) {
            System.out.println("No path found.");
            return;
        }

        double totalCost = 0.0;

        System.out.println("\nShortest path from station " + originId + " to station " + destinationId + ":");

        Iterator<Map.Entry<String, Double>> iterator = pathMap.entrySet().iterator();


        Map.Entry<String, Double> first = iterator.next();
        System.out.print(first.getKey());


        while (iterator.hasNext()) {
            Map.Entry<String, Double> entry = iterator.next();
            double cost = entry.getValue();

            System.out.print(" -> " + entry.getKey() + " (Cost: " + cost + ")");
            totalCost += cost;
        }

        System.out.println();
        System.out.println("Total Cost: " + totalCost);
    }



    public int requestStationId(String type) {
        int id;
        do {
            id = Utility.readIntegerFromConsole("Enter " + type + " station ID (positive integer): ");
            if (id < 0) {
                System.out.println("Station ID must be positive. Try again.");
            }
        } while (id < 0);
        return id;
    }
}
