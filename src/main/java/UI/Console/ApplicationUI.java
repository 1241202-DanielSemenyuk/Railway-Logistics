package UI.Console;

import UI.*;
import Utilities.Utility;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Scanner;

public class ApplicationUI implements Runnable {

    private final WarehouseManagementUI warehouseUI;
    private final OrderEigibilityAllocationUI orderEligibilityUI;
    private final ReturnedGoodsUI returnedGoodsUI;
    private final CalculateDistanceUI calculateDistanceUI;
    private final StationManagerUI stationManagerUI;
    private final ProximitySearchUI proximitySearchUI;
    private final RangeSearchUI rangeSearchUI;
    private final SchedulerUI schedulerUI;
    private final BelgiumRailwayUI belgiumRailwayUI;
    private final ShortestPathUI shortestPathUI;
    private final FlowBetweenHubsUI flowBetweenHubsUI;
    private final MinimalBackboneUI minimalBackboneUI;
    private final RoutePlannerUI routePlannerUI;
    private final AssembleAssignTrainUI assembleAssignTrainUI;
    private final HubCentralityUI hubCentralityUI;

    public ApplicationUI() throws SQLException, IOException {
        this.warehouseUI = new WarehouseManagementUI();
        this.orderEligibilityUI = new OrderEigibilityAllocationUI();
        this.returnedGoodsUI = new ReturnedGoodsUI();
        this.calculateDistanceUI = new CalculateDistanceUI();
        this.stationManagerUI = new StationManagerUI();
        this.proximitySearchUI = new ProximitySearchUI();
        this.rangeSearchUI = new RangeSearchUI();
        this.schedulerUI = new SchedulerUI();
        this.shortestPathUI = new ShortestPathUI();
        this.belgiumRailwayUI = new BelgiumRailwayUI();
        this.flowBetweenHubsUI = new FlowBetweenHubsUI();
        this.minimalBackboneUI = new MinimalBackboneUI();
        this.routePlannerUI = new RoutePlannerUI();
        this.assembleAssignTrainUI = new AssembleAssignTrainUI();
        this.hubCentralityUI = new HubCentralityUI();
    }

    @Override
    public void run() {
        Scanner sc = new Scanner(System.in);
        int mainOption;

        do {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1 - USEI01 - Warehouse Management System");
            System.out.println("2 - USEI02 - Order Eligibility & Allocation");
            System.out.println("3 - USEI05 - Returned Goods Processing");
            System.out.println("4 - Station & Search Manager");
            System.out.println("5 - Belgium Railway Network");
            System.out.println("6 - Logistics & Scheduling");
            System.out.println("0 - Exit");

            mainOption = Utility.readIntegerFromConsole("Select an option: ");

            switch (mainOption) {
                case 1 -> warehouseUI.run();
                case 2 -> orderEligibilityUI.run();
                case 3 -> returnedGoodsUI.run();
                case 4 -> runStationManagerMenu();
                case 5 -> runBelgiumRailwayNetworkMenu();
                case 6 -> runLogisticsMenu();
                case 0 -> System.out.println("Exiting application. Goodbye!");
                default -> System.out.println("Invalid option. Try again.");
            }
        } while (mainOption != 0);
    }

    private void runStationManagerMenu() {
        int option;
        do {
            System.out.println("\n--- Station & Search Manager ---");
            System.out.println("1 - USEI06 & USEI07 - Access Station Manager");
            System.out.println("2 - USEI08 - Range Search (Area Search with Filters)");
            System.out.println("3 - USEI09 - Proximity Search (Nearest-N with Filters)");
            System.out.println("0 - Back to Main Menu");

            option = Utility.readIntegerFromConsole("Select an option: ");

            switch (option) {
                case 1 -> stationManagerUI.run();
                case 2 -> rangeSearchUI.run();
                case 3 -> proximitySearchUI.run();
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid option. Try again.");
            }
        } while (option != 0);
    }

    private void runBelgiumRailwayNetworkMenu() {
        int option;
        do {
            System.out.println("\n=== Belgium Railway Network ===");
            System.out.println("1 - USEI11 - Direct Plan Upgrade");
            System.out.println("2 - USEI14 - Maximum flow between two Stations");
            System.out.println("3 - USEI15 - Get Shortest Path Between two Stations");
            System.out.println("4 - USEI12 - Minimal Backbone Network");
            System.out.println("5 - USEI13 - Rail Hub Centrality Analysis");
            System.out.println("0 - Back to Main Menu");

            option = Utility.readIntegerFromConsole("Select an option: ");

            switch (option) {
                case 1 -> belgiumRailwayUI.run();
                case 2 -> flowBetweenHubsUI.run();
                case 3 -> shortestPathUI.run();
                case 4 -> minimalBackboneUI.run();
                case 5 -> hubCentralityUI.run();
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid option. Try again.");
            }
        } while (option != 0);
    }

    private void runLogisticsMenu() {
        int option;
        do {
            System.out.println("\n--- Logistics & Scheduling ---");
            System.out.println("1 - USLP03 - Calculate time between two facilities");
            System.out.println("2 - USLP07 - Schedule a Train Route");
            System.out.println("3 - USLP08 - Route Planner (Assign Routes to Freights)");
            System.out.println("4 - USLP09 - Route Planner (Assign Rolling Stock to Freights)");
            System.out.println("0 - Back to Main Menu");

            option = Utility.readIntegerFromConsole("Select an option: ");

            switch (option) {
                case 1 -> calculateDistanceUI.run();
                case 2 -> schedulerUI.run();
                case 3 -> routePlannerUI.run();
                case 4 -> assembleAssignTrainUI.run();
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid option. Try again.");
            }
        } while (option != 0);
    }
}
