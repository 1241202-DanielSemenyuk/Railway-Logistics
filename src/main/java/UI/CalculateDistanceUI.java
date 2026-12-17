package UI;

import Controller.CalculateDistanceController;
import DTO.LocomotiveDTO;
import model.RailwaySystem.Facility.Facility;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

public class CalculateDistanceUI implements Runnable {

    private final CalculateDistanceController controller;
    private LocomotiveDTO locomotiveDTO;
    private String startFacility, endFacility;
    private final Scanner sc;

    public CalculateDistanceUI() {
        this.controller = new CalculateDistanceController();
        this.sc = new Scanner(System.in);
    }

    @Override
    public void run() {
        requestData();
        submitData();
    }

    public void requestData() {
        selectLocomotiveModel();
        selectStartFacility();
        selectEndFacility();
    }

    public void selectLocomotiveModel() {
        System.out.println("=======================================");
        System.out.println("SELECT A LOCOMOTIVE MODEL:");
        System.out.println("=======================================");

        List<LocomotiveDTO> dtos = controller.getLocomotivesDTO();

        for (int i = 0; i < dtos.size(); i++) {
            System.out.println((i + 1) + " - LOCOMOTIVE MODEL: " + dtos.get(i));
        }

        int selectedIndex = -1;
        while (selectedIndex < 1 || selectedIndex > dtos.size()) {
            System.out.print("Please select a locomotive model (1-" + dtos.size() + "): ");
            if (sc.hasNextInt()) {
                selectedIndex = sc.nextInt();
                if (selectedIndex < 1 || selectedIndex > dtos.size()) {
                    System.out.println("This locomotive model does not exist.");
                }
            } else {
                System.out.println("Invalid input. Enter a number.");
                sc.next(); // descarta entrada inválida
            }
        }

        locomotiveDTO = dtos.get(selectedIndex - 1);
    }

    public void selectStartFacility() {
        System.out.println("=======================================");
        System.out.println("SELECT A START FACILITY:");
        System.out.println("=======================================");

        HashMap<Integer, Facility> dtos = controller.getFacilitiesDTO();

        List<Facility> list = new ArrayList<>(dtos.values());

        // Mostrar opções
        for (int i = 0; i < list.size(); i++) {
            System.out.println((i + 1) + " - " + list.get(i).getName());
        }

        int selectedIndex = -1;
        while (selectedIndex < 1 || selectedIndex > list.size()) {
            System.out.print("Please select a facility (1-" + list.size() + "): ");
            if (sc.hasNextInt()) {
                selectedIndex = sc.nextInt();
                if (selectedIndex < 1 || selectedIndex > list.size()) {
                    System.out.println("This facility does not exist.");
                }
            } else {
                System.out.println("Invalid input. Enter a number.");
                sc.next();
            }
        }

        Facility selected = list.get(selectedIndex - 1);
        startFacility = selected.getName();
    }


    public void selectEndFacility() {
        System.out.println("=======================================");
        System.out.println("SELECT AN END FACILITY:");
        System.out.println("=======================================");

        List<String> dtos = controller.getConnectingFacilities(startFacility);

        for (int i = 0; i < dtos.size(); i++) {
            System.out.println((i + 1) + "\t" + dtos.get(i));
        }

        int selectedIndex = -1;
        while (selectedIndex < 1 || selectedIndex > dtos.size()) {
            System.out.print("Please select a facility (1-" + dtos.size() + "): ");
            if (sc.hasNextInt()) {
                selectedIndex = sc.nextInt();
                if (selectedIndex < 1 || selectedIndex > dtos.size()) {
                    System.out.println("This facility does not exist.");
                }
            } else {
                System.out.println("Invalid input. Enter a number.");
                sc.next();
            }
        }

        endFacility = dtos.get(selectedIndex - 1);
    }

    public void submitData() {
        try {
            double time = controller.calculateTime(startFacility, endFacility, locomotiveDTO);
            System.out.println(String.format(
                    "The time it takes from %s to %s is %.2f hours",
                    startFacility, endFacility, time
            ));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
