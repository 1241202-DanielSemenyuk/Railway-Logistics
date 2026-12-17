package UI;

import Controller.SchedulerController;
import Utilities.Utility;
import databaseMngt.QueryExecutor;
import model.RailwaySystem.Facility.Facility;
import model.RailwaySystem.Schedule.Schedule;
import model.RailwaySystem.Schedule.Scheduler;
import model.RollingStock.Train;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class SchedulerUI implements Runnable {

    private final SchedulerController controller;
    private Train train;
    private LocalDateTime departureTime;

    public SchedulerUI() {
        this.controller = new SchedulerController();
    }

    @Override
    public void run() {
        try {
            requestData();
            submitData();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public void requestData() {
        selectTrain();

        try {
            selectRoute();
        } catch (SQLException e) {

        }

        if (train.getRoute() == null)
            return;

        requestDepartureTime();
    }

    public void selectTrain() {
        System.out.println("=======================================");
        System.out.println("SELECT A TRAIN:");
        System.out.println("=======================================");

        List<Train> trains = controller.getUnscheduledTrains();

        if (trains.isEmpty()) {
            System.out.println("No unscheduled trains available.");
            train = null;
            return;
        }

        int option;

        do {
            for (int i = 0; i < trains.size(); i++) {
                System.out.println((i + 1) + "---------\n" + trains.get(i));
            }
            option = Utility.readIntegerFromConsole("Select Train:");
            option--;
        } while (option < 0 || option >= trains.size());

        train = trains.get(option);
    }

    private void selectRoute() throws SQLException {
        if (train == null)
            return;

        System.out.println("=======================================");
        System.out.println("SELECT MODE:");
        System.out.println("1 - Auto (Route Planner)");
        System.out.println("2 - Manual");
        int mode = Utility.readIntegerFromConsole("Option: ");

        if (mode == 1) {
            List<Facility> autoRoute = controller.calculateAutoRoute(train);
            if (autoRoute == null || autoRoute.isEmpty()) {
                System.out.println("Could not calculate automatic route (missing plan or path). Switching to Manual.");
                manualRouteSelection();
            } else {
                System.out.println("Calculated Route:");
                for (Facility f : autoRoute)
                    System.out.println(" -> " + f.getName());

                System.out.println("Confirm? (1-Yes, 2-No)");
                if (Utility.readIntegerFromConsole("Choice:") == 1) {
                    train.setRoute(autoRoute);
                } else {
                    manualRouteSelection();
                }
            }
        } else {
            manualRouteSelection();
        }
    }

    private void manualRouteSelection() throws SQLException {
        HashSet<Integer> chosenKeys = new HashSet<>();
        HashMap<Integer, Facility> facilities = QueryExecutor.getInstance().queryGetFacilities();
        List<Facility> route = new LinkedList<>();

        List<Map.Entry<Integer, Facility>> possible = new ArrayList<>(facilities.entrySet());

        while (true) {
            System.out.println("=====================================");
            System.out.println("SELECT STATIONS (Current: " + route.size() + "):");

            int printed = 0;

            for (int i = 0; i < possible.size(); i++) {
                int key = possible.get(i).getKey();
                Facility f = possible.get(i).getValue();

                if (!chosenKeys.contains(key)) {
                    System.out.println((printed + 1) + " - " + f.getName());
                    printed++;
                }
            }

            System.out.println("0 - Options (Save / Exit)");

            int option;

            if (printed == 0) {
                System.out.println("End of line.");
                option = 0;
            } else {
                option = Utility.readIntegerFromConsole("Select Station:");
            }

            if (option == 0) {
                System.out.println("--- OPTIONS ---");
                System.out.println("1 - Save Route");
                System.out.println("2 - Exit (Discard)");
                if (printed > 0)
                    System.out.println("3 - Continue Selecting");

                int decision = Utility.readIntegerFromConsole("Choice:");

                if (decision == 1) {
                    train.setRoute(route);
                    System.out.println("Route saved.");
                    return;
                } else if (decision == 2) {
                    System.out.println("Exited without saving.");
                    return;
                } else if (decision == 3 && printed > 0) {
                    continue;
                } else {
                    System.out.println("Invalid choice.");
                    if (printed == 0)
                        return;
                    continue;
                }
            }

            if (option < 1 || option > printed) {
                System.out.println("Invalid option.");
                continue;
            }

            int count = 0;
            Map.Entry<Integer, Facility> selected = null;

            for (Map.Entry<Integer, Facility> entry : possible) {
                if (!chosenKeys.contains(entry.getKey())) {
                    count++;
                    if (count == option) {
                        selected = entry;
                        break;
                    }
                }
            }

            if (selected == null)
                continue;

            chosenKeys.add(selected.getKey());
            route.add(selected.getValue());

            possible = new ArrayList<>(
                    QueryExecutor.getInstance().getConnectedFacilities(selected.getKey()).entrySet());
        }
    }

    private void requestDepartureTime() {
        // Define o formato esperado
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        boolean valid = false;

        System.out.println("=====================================");
        System.out.println("SELECT DEPARTURE TIME:");

        while (!valid) {

            String input = Utility.readLineFromConsole("Enter date (dd/MM/yyyy HH:mm): ");

            try {
                this.departureTime = LocalDateTime.parse(input, formatter);
                valid = true;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid format! Please use exactly dd/MM/yyyy HH:mm");
            }
        }
    }

    public void submitData() throws SQLException {

        if (train.getRoute() == null) {
            return;
        }

        Schedule s = Scheduler.getInstance().dispatchTrain(train, departureTime);

        System.out.println(s);
    }
}