package UI;

import Controller.StationManagerController;
import DTO.StationDTO;
import Utilities.Utility;
import DTO.RadiusSearchResultDTO;

import java.util.ArrayList;
import java.util.List;

public class StationManagerUI implements Runnable {

    private final StationManagerController controller;

    public StationManagerUI() {
        controller = new StationManagerController();
    }

    @Override
    public void run() {

        while (true) {

            try{
                System.out.println("\n=== STATION MANAGER ===");
                System.out.println("1 - Search by Latitude");
                System.out.println("2 - Search by Longitude");
                System.out.println("3 - Search by Time Zone Group");
                System.out.println("4 - Search by Country");
                System.out.println("5 - Search by Multiple Time Zone Groups");
                System.out.println("6 - Search by Time Zone Group and Country");
                System.out.println("7 - Build Location KD-Tree");
                System.out.println("8 - Radius Search (USEI10)");
                System.out.println("0 - Back");

                int option = Utility.readIntegerFromConsole("Option: ");

                switch (option) {

                    case 1 -> searchByLatitude();
                    case 2 -> searchByLongitude();
                    case 3 -> searchByTimeZoneGroup();
                    case 4 -> searchByCountry();
                    case 5 -> searchByMultipleTimeZoneGroups();
                    case 6 -> searchByTimeZoneGroupAndCountry();
                    case 7 -> buildKDTree();
                    case 8 -> radiusSearch();
                    case 0 -> {
                        System.out.println("Returning...");
                        return;
                    }

                    default -> System.out.println("Invalid option.");
                }
            }catch (Exception e){
                System.out.println("No results found.");
            }


        }
    }

    // -------------------------------------------------------------
    // HELPER METHODS
    // -------------------------------------------------------------

    private void radiusSearch(){
        double lat =  Utility.readDoubleFromConsole("Center latitude: ");
        double lon = Utility.readDoubleFromConsole("Center longitude: ");
        double radiusKm = Utility.readDoubleFromConsole("Radius (km): ");
        try {
            RadiusSearchResultDTO dto = controller.radiusSearch(lat, lon, radiusKm);
            System.out.println("\n--- RADIUS SEARCH RESULTS (ordered) ---");
            // inOrder() yields the station names (values)
            dto.getSorted().inOrder().forEach(distanceNameKey -> System.out.println(distanceNameKey.getName()));
            System.out.println("\nSummary by Country:");
            dto.getByCountry().forEach((c, cnt) -> System.out.println(c + ": " + cnt));
            System.out.println("\nSummary by isCity:");
            dto.getByIsCity().forEach((isCity, cnt) ->
                    System.out.println((isCity ? "City" : "Non-City") + ": " + cnt));
            System.out.println("\nComplexity: " + dto.getComplexity());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void searchByLatitude() {
        double lat = Utility.readDoubleFromConsole("Latitude: ");
        showStations(controller.getStationsByLatitude(lat));
    }

    private void searchByLongitude() {
        double lon = Utility.readDoubleFromConsole("Longitude: ");
        showStations(controller.getStationsByLongitude(lon));
    }

    private void searchByTimeZoneGroup() {
        String tz = Utility.readLineFromConsole("Time Zone Group: ");
        showStations(controller.getStationsByTimeZoneGroup(tz));
    }

    private void searchByCountry() {
        String country = Utility.readLineFromConsole("Country: ");
        showStations(controller.getStationsByCountry(country));
    }

    private void searchByMultipleTimeZoneGroups() {
        String input = Utility.readLineFromConsole("Enter time zone groups separated by comma: ");
        String[] groups = input.split(",");
        for (int i = 0; i < groups.length; i++) {
            groups[i] = groups[i].trim();
        }
        showStations(controller.getStationsByTimeZoneGroupWindow(List.of(groups)));
    }

    private void searchByTimeZoneGroupAndCountry() {
        String tzGroup = Utility.readLineFromConsole("Time Zone Group: ");
        String country = Utility.readLineFromConsole("Country: ");
        showStations(controller.getStationsByTimeZoneGroupAndCountry(tzGroup.trim(), country.trim()));
    }

    private void showStations(List<StationDTO> list) {
        if (list.isEmpty()) {
            System.out.println("\nNo results found.");
            return;
        }

        System.out.println("\n--- RESULTS ---");
        for (StationDTO dto : list) {
            System.out.println(dto);
        }
        System.out.println("\nTotal Occurrences: " + list.size());
    }

    private void buildKDTree() {
        try {
            String result = controller.buildLocationTree();
            System.out.println("\n" + result);
        }catch (Exception e) {
            System.out.println("\nError: " + e.getMessage());
        }

    }
}
