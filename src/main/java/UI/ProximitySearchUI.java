package UI;

import Controller.ProximitySearchController;
import Utilities.Utility;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class ProximitySearchUI implements Runnable {

    public final ProximitySearchController controller;

    private double latitude;
    private double longitude;
    private int n;
    private String filter;

    public ProximitySearchUI() {
        this.controller = new ProximitySearchController();
    }

    @Override
    public void run() {
        requestData();
        submitData();
    }

    public void requestData() {
        latitude = requestLatitude();
        longitude = requestLongitude();
        n = requestN();
        filter = requestFilter();
    }

    public void submitData() {
        LinkedList<String> nearestStations = controller.proximitySearch(n, latitude, longitude, filter);
        if (nearestStations == null) {
            System.out.println("KD Tree must be built beforehand!");
        } else {
            System.out.println("\nNearest " + n + " stations (filter: " + filter + "):");
            int index = 1;
            for (String station : nearestStations) {
                System.out.println(index + " - " + station);
                index++;
            }
            System.out.println("Total: " + (index-1));
        }
    }

    public double requestLatitude() {
        double value;
        do {
            value = Utility.readDoubleFromConsole("Enter latitude (-90 to 90):");
            if (value < -90 || value > 90) {
                System.out.println("Latitude must be between -90 and 90.\n");
                value = Double.NaN;
            }
        } while (Double.isNaN(value));
        return value;
    }

    public double requestLongitude() {
        double value;
        do {
            value = Utility.readDoubleFromConsole("Enter longitude (-180 to 180):");
            if (value < -180 || value > 180) {
                System.out.println("Longitude must be between -180 and 180.");
                value = Double.NaN;
            }
        } while (Double.isNaN(value));
        return value;
    }

    public int requestN() {
        int value;
        do {
            value = Utility.readIntegerFromConsole("Enter how many nearest stations you want (N > 0)\n");
            if (value <= 0) {
                System.out.println("N must be greater than 0.");
            }
        } while (value <= 0);
        return value;
    }

    public String requestFilter() {
        List<String> filters = Arrays.asList("None", "CET", "WET/GMT", "FET", "EET");
        System.out.println("\nSelect a timezone filter:\n");
        for (int i = 0; i < filters.size(); i++) {
            System.out.println("  " + (i + 1) + " - " + filters.get(i));
        }

        int inputNum;
        do {
            inputNum = Utility.readIntegerFromConsole("Choose an option (1-" + filters.size() + ")");
            if (inputNum < 1 || inputNum > filters.size()) {
                System.out.println("Invalid option. Try again.");
            }
        } while (inputNum < 1 || inputNum > filters.size());

        String chosen = filters.get(inputNum - 1);
        return chosen;
    }
}
