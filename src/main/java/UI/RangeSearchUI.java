package UI;

import Controller.RangeSearchController;
import Utilities.Utility;

import java.util.LinkedList;

public class RangeSearchUI {

    public final RangeSearchController controller;

    private double latMin;
    private double latMax;
    private double lonMin;
    private double lonMax;
    private Boolean isCity;         // null = no filter
    private Boolean isMainStation;  // null = no filter
    private String countryFilter;   // "all" = no filter

    public RangeSearchUI() {
        this.controller = new RangeSearchController();
    }

    public void run() {
        requestData();
        submitData();
    }

    private void requestData() {
        System.out.println("\n=== RANGE SEARCH ===");

        latMin = requestLatitude("Enter minimum latitude (-90 to 90): ");
        latMax = requestLatitude("Enter maximum latitude (-90 to 90): ");

        lonMin = requestLongitude("Enter minimum longitude (-180 to 180): ");
        lonMax = requestLongitude("Enter maximum longitude (-180 to 180): ");

        if (latMax < latMin) {
            System.out.println("Max latitude < Min latitude. Swapping values.");
            double tmp = latMax; latMax = latMin; latMin = tmp;
        }
        if (lonMax < lonMin) {
            System.out.println("Max longitude < Min longitude. Swapping values.");
            double tmp = lonMax; lonMax = lonMin; lonMin = tmp;
        }

        isCity = requestBooleanFilter("Filter by city station? (Y/N or Enter for none): ");
        isMainStation = requestBooleanFilter("Filter by main station? (Y/N or Enter for none): ");
        countryFilter = requestCountryFilter();
    }

    private void submitData() {
        LinkedList<String> results = controller.searchByArea(
                latMin, latMax, lonMin, lonMax,
                isCity, isMainStation, countryFilter
        );

        if (results == null) {
            System.out.println("KD Tree must be built beforehand!");
            return;
        }

        System.out.println("\nStations inside the rectangle:");
        System.out.println("[LatMin=" + latMin + ", LatMax=" + latMax +
                ", LonMin=" + lonMin + ", LonMax=" + lonMax + "]");
        System.out.println("Filters: city=" + isCity +
                ", mainStation=" + isMainStation +
                ", country=" + countryFilter);

        int i = 1;
        for (String st : results) {
            System.out.println(i + " - " + st);
            i++;
        }
        System.out.println("Total: " + (i-1));
    }

    private double requestLatitude(String msg) {
        double value;
        do {
            value = Utility.readDoubleFromConsole(msg);
            if (value < -90 || value > 90) {
                System.out.println("Latitude must be between -90 and 90.\n");
                value = Double.NaN;
            }
        } while (Double.isNaN(value));
        return value;
    }

    private double requestLongitude(String msg) {
        double value;
        do {
            value = Utility.readDoubleFromConsole(msg);
            if (value < -180 || value > 180) {
                System.out.println("Longitude must be between -180 and 180.\n");
                value = Double.NaN;
            }
        } while (Double.isNaN(value));
        return value;
    }


    private Boolean requestBooleanFilter(String msg) {
        String input = Utility.readLineFromConsole(msg).trim().toLowerCase();

        if (input.isEmpty()) return null;  // no filter
        if (input.equals("y")) return true;
        if (input.equals("n")) return false;

        System.out.println("Invalid input. No filter will be applied.");
        return null;
    }

    private String requestCountryFilter() {
        String input = "";
        while (input.isEmpty()) {
            input = Utility.readLineFromConsole("Enter country filter (or 'all' for no filter):").trim();

            if (input.isEmpty()) {
                input = "all";
            }

            if (!input.equalsIgnoreCase("all") && input.length() != 2) {
                System.out.println("Invalid country code (PT, IT, ES or 'all'). Try again.");
                input = "";
            }
        }

        return input;
    }


}
