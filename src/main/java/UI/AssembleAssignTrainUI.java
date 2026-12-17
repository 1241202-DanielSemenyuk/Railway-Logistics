package UI;

import Controller.AssembleAssignTrainController;
import DTO.FreightDTO;
import DTO.LocomotivesDTO;
import DTO.WagonDTO;
import Utilities.Utility;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AssembleAssignTrainUI implements Runnable {

    private final AssembleAssignTrainController ctrl;
    private FreightDTO selectedFreight;
    private List<WagonDTO> selectedWagons;
    private List<LocomotivesDTO> selectedLocomotives;
    private boolean weightSatisfied;
    private boolean tractionSatisfied;
    private int trainID;
    private Date date;
    private String operatorID;

    public AssembleAssignTrainUI() {
        this.ctrl = new AssembleAssignTrainController();
    }

    @Override
    public void run() {
        System.out.println("\n=== USLP09 - Assemble and assign a train to a route ===");
        try {
            requestData();

            if (selectedFreight == null || !weightSatisfied || !tractionSatisfied) {
                System.out.printf("%nTrain assembly could not be completed. Returning to main menu.%n");
                return;
            }

            submitData();
        } catch (Exception e) {
            System.out.println("\nAn error occurred while assembling the train. Returning to main menu.");
            e.printStackTrace();
        }
    }

    private void requestData() {

        requestFreight();

        if (selectedFreight == null) {
            System.out.printf("%nNo freight selected. Returning to main menu.%n");
            return;
        }

        assembleTrain();
    }

    private void submitData() {

        ctrl.assignTrainToFreight(selectedFreight, selectedWagons, selectedLocomotives, trainID);

    }

    private void assembleTrain() {
        System.out.println("\nAssembling train for the selected freight:");

        double freightTotalWeight = ctrl.getFreightTotalWeight(selectedFreight.getFreightID());
        int goodType = selectedFreight.getFreightType();

        System.out.printf("Type of goods: %d%n", goodType);
        System.out.printf("Total cargo weight: %.2f KGs%n", freightTotalWeight);

        selectWagons(goodType, freightTotalWeight);

        if (weightSatisfied) {
            selectLocomotives(freightTotalWeight);
        } else {
            System.out.println("\nCannot proceed because the freight weight requirement was not satisfied.");
            return;
        }

        if (tractionSatisfied) {
            requestTrain();
        } else {
            System.out.println(
                    "\n Can not proceed to assign train ID because the selected locomotive(s) dont have enought traction to pull the composition.");
        }

    }

    private void requestTrain() {

        operatorID = Utility.readLineFromConsole("\nEnter a unique operator ID for this train: ");

        do {

            trainID = Utility.readIntegerFromConsole("\nEnter a unique Train ID for this train: ");

            if (trainID <= 0) {
                System.out.println("Train ID must be a positive integer. Please try again.");
            }

        } while (trainID <= 0);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        dateFormat.setLenient(false);

        while (date == null) {
            String dateStr = Utility
                    .readLineFromConsole("Enter date and time (dd-MM-yyyy HH:mm) for the scheduled train start: ");
            try {
                date = dateFormat.parse(dateStr);
            } catch (ParseException e) {
                System.out.println("Invalid format. Use day-month-year hour:minute (e.g., 25-12-2025 14:30).");
            }
        }

        double calculatedLength = ctrl.getMaxTrainLength(selectedLocomotives, selectedWagons);
        System.out.printf("\nCalculated Train Length: %.2f meters\n", calculatedLength);

        double maxLengthInput = 0.0;
        do {
            maxLengthInput = Utility
                    .readDoubleFromConsole("Enter the Train Max Length (must be >= calculated length): ");
            if (maxLengthInput < calculatedLength) {
                System.out.println("Invalid Max Length. It cannot be smaller than the actual train length.");
            }
        } while (maxLengthInput < calculatedLength);

        ctrl.registerTrain(trainID, date, maxLengthInput, operatorID);

    }

    private void selectLocomotives(double freightWeight) {

        double totalCompositionWeight = freightWeight + ctrl.getTotalWagonsWeight(selectedWagons);
        double minimumForceRequired = ctrl.calculateMinimumForceRequired(totalCompositionWeight);

        List<LocomotivesDTO> availableLocomotives = ctrl.getAvailableLocomotives();

        if (availableLocomotives.isEmpty()) {
            System.out.println("No available locomotives.");
            tractionSatisfied = false;
            return;
        }

        selectedLocomotives = new ArrayList<>();
        double accumulatedTraction = 0.0;

        while (accumulatedTraction < minimumForceRequired && !availableLocomotives.isEmpty()) {
            System.out.printf("%nTotal minimum traction needed: %.2f kN | Current accumulated: %.2f kN%n",
                    minimumForceRequired, accumulatedTraction);
            printLocomotivesTable(availableLocomotives);

            int option = Utility.readIntegerFromConsole("Select a locomotive to add (0 to cancel): ");

            if (option == 0) {
                System.out.println("Selection cancelled.");
                break;
            }

            int idx = option - 1;
            if (idx < 0 || idx >= availableLocomotives.size()) {
                System.out.println("Invalid option. Try again.");
                continue;
            }

            LocomotivesDTO chosenLocomotive = availableLocomotives.get(idx);
            selectedLocomotives.add(chosenLocomotive);
            accumulatedTraction += chosenLocomotive.getTractionPower();

            System.out.printf("Added locomotive %s (Traction: %.2f kN) | Accumulated traction: %.2f kN%n",
                    chosenLocomotive.getName(), chosenLocomotive.getTractionPower(), accumulatedTraction);

            // Remove from available list to avoid selecting it again
            availableLocomotives.remove(idx);
        }

        if (accumulatedTraction >= minimumForceRequired) {
            tractionSatisfied = true;
            System.out.println("\nTraction requirement satisfied!");
        } else {
            tractionSatisfied = false;
            System.out.println("\nNot enough locomotives selected to satisfy traction requirement.");
        }

        System.out.println("\nSelected locomotives:");
        printLocomotivesTable(selectedLocomotives);
    }

    private void printLocomotivesTable(List<LocomotivesDTO> locomotives) {
        if (locomotives == null || locomotives.isEmpty()) {
            System.out.println("No locomotives to display.");
            return;
        }

        System.out.println(
                "-----------------------------------------------------------------------------------------------");
        System.out.printf("| %-3s | %-20s | %-15s | %-15s | %-15s | %-10s |\n",
                "No", "Name", "Plate Number", "Traction (kN)", "Power (HP)", "STATUS");
        System.out.println(
                "-----------------------------------------------------------------------------------------------");

        int index = 1;
        for (LocomotivesDTO loco : locomotives) {
            String status = loco.isAssigned() ? "IN SERVICE" : "PARKED";

            System.out.printf("| %-3d | %-20s | %-15s | %-15.2f | %-15.2f | %-10s |\n",
                    index++,
                    loco.getName(),
                    loco.getPlateNumber(),
                    loco.getTractionPower(),
                    loco.getPower(),
                    status);
        }

        System.out.println(
                "-----------------------------------------------------------------------------------------------");
    }

    private void selectWagons(int goodType, double totalWeight) {

        List<WagonDTO> availableWagons = ctrl.getAvailableWagons(goodType);

        if (availableWagons.isEmpty()) {
            System.out.println("No available wagons for the specified good type.");
            weightSatisfied = false;
            return;
        }

        selectedWagons = new ArrayList<>();
        double accumulatedWeight = 0.0;

        while (accumulatedWeight < totalWeight && !availableWagons.isEmpty()) {
            System.out.printf("%nTotal weight needed: %.2f KGs | Current accumulated: %.2f KGs%n", totalWeight,
                    accumulatedWeight);
            printWagonsTable(availableWagons, selectedFreight.getOriginId());

            int option = Utility.readIntegerFromConsole("Select a wagon to add (0 to cancel): ");

            if (option == 0) {
                System.out.println("Selection cancelled.");
                break;
            }

            int idx = option - 1;
            if (idx < 0 || idx >= availableWagons.size()) {
                System.out.println("Invalid option. Try again.");
                continue;
            }

            WagonDTO chosenWagon = availableWagons.get(idx);
            selectedWagons.add(chosenWagon);
            accumulatedWeight += chosenWagon.getPayloadCapacity();

            // Remove from available list so it can't be chosen again
            availableWagons.remove(idx);

            System.out.printf("Added wagon %s (%.1f KGs) | Accumulated weight: %.2f KGs%n",
                    chosenWagon.getPlateNumber(), chosenWagon.getPayloadCapacity(), accumulatedWeight);
        }

        // Se o peso necessário não for atingido e não há mais wagons disponíveis
        if (accumulatedWeight < totalWeight && availableWagons.isEmpty()) {
            weightSatisfied = false;
            System.out.println(
                    "\n Not enough wagons available to transport this freight. Operation impossible with current wagons.");
        } else if (accumulatedWeight >= totalWeight) {
            weightSatisfied = true;
            System.out.println("\n Freight weight requirement satisfied!");
        } else {
            System.out.println("\nSelection cancelled before reaching freight weight requirement.");
        }

        System.out.println("\nSelected wagons:");
        printWagonsTable(selectedWagons, selectedFreight.getOriginId());
    }

    private void requestFreight() {
        List<FreightDTO> freights = ctrl.getAvailableFreights();

        if (freights.isEmpty()) {
            System.out.println("No available freights.");
            return;
        }

        int option;
        int idx;

        do {
            printAvailableFreights(freights);

            option = Utility.readIntegerFromConsole("Select Freight (0 to cancel): ");

            if (option == 0) {
                System.out.println("Operation cancelled.");
                selectedFreight = null;
                return;
            }

            idx = option - 1;

            if (idx < 0 || idx >= freights.size()) {
                System.out.println("Invalid option. Please try again.\n");
            }

        } while (idx < 0 || idx >= freights.size());

        selectedFreight = freights.get(idx);
        System.out.println("\nSelected Freight:");
        printAvailableFreights(List.of(selectedFreight));
    }

    private void printAvailableFreights(List<FreightDTO> freightDTO) {

        System.out.println("\n┌──────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│                              AVAILABLE FREIGHTS                                  │");
        System.out.println("├────┬──────────┬──────────────────────┬──────────────────────┬────────────┬───────┤");
        System.out.println("│ #  │ Freight  │ Origin               │ Destination          │ Date       │ Type  │");
        System.out.println("├────┼──────────┼──────────────────────┼──────────────────────┼────────────┼───────┤");

        for (int i = 0; i < freightDTO.size(); i++) {
            FreightDTO f = freightDTO.get(i);

            String origin = ctrl.getStationName(f.getOriginId());
            String dest = ctrl.getStationName(f.getDestinationId());

            String originText = origin + " (" + f.getOriginId() + ")";
            String destText = dest + " (" + f.getDestinationId() + ")";

            System.out.printf(
                    "│ %-2d │ %-8d │%s│%s│ %-10s │ %-5d │%n",
                    i + 1,
                    f.getFreightID(),
                    fit(originText, 22),
                    fit(destText, 22),
                    f.getCreationDate(),
                    f.getFreightType());
        }

        System.out.println("└────┴──────────┴──────────────────────┴──────────────────────┴────────────┴───────┘");
    }

    private String fit(String text, int width) {
        if (text.length() <= width) {
            return String.format("%-" + width + "s", text);
        }
        return text.substring(0, width - 1) + "…";
    }

    private void printWagonsTable(List<WagonDTO> wagons, int originId) {
        // Cabeçalho atualizado com STATUS
        System.out.println(
                "---------------------------------------------------------------------------------------------------------------------------");
        System.out.printf("| %-10s | %-7s | %-25s | %-9s | %-14s | %-18s | %-14s | %-10s |\n",
                "PlateNumber", "ModelID", "ModelName", "GoodType", "PayloadCapacity(KGs)", "DistanceFromOrigin",
                "HomeFacilityID", "STATUS");
        System.out.println(
                "---------------------------------------------------------------------------------------------------------------------------");

        for (WagonDTO wagon : wagons) {
            double distanceFromOrigin = ctrl.getDistanceFromOrigin(originId, wagon.getHomeFacilityID());
            String status = wagon.isAssigned() ? "IN SERVICE" : "PARKED";

            System.out.printf("| %-10s | %-7d | %-25s | %-9d | %-14.1f | %-18.1f | %-14d | %-10s |\n",
                    wagon.getPlateNumber(),
                    wagon.getModelID(),
                    wagon.getModelName(),
                    wagon.getGoodType(),
                    wagon.getPayloadCapacity(),
                    distanceFromOrigin,
                    wagon.getHomeFacilityID(),
                    status);
        }

        System.out.println(
                "---------------------------------------------------------------------------------------------------------------------------");
    }

}
