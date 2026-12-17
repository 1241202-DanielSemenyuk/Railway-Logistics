package UI;

import Controller.RoutePlannerController;
import DTO.FreightDTO;
import Utilities.Utility;
import graph.Station;
import model.GoodType;
import repository.StationDBRepository;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class RoutePlannerUI implements Runnable {

    private final RoutePlannerController controller;
    private final StationDBRepository stationRepository = new StationDBRepository();

    public RoutePlannerUI() {
        this.controller = new RoutePlannerController();
    }

    @Override
    public void run() {

        while (true) {
            System.out.println("\n=== USLP08 - Route Planner ===");
            System.out.println("1. Select Pending Freight");
            System.out.println("2. Create New Freight");
            System.out.println("0. Back");

            int option = Utility.readIntegerFromConsole("Option: ");

            switch (option) {
                case 1:
                    selectFreight();
                    break;
                case 2:
                    createFreight();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void selectFreight() {
        List<FreightDTO> pendings = controller.getPendingFreights();

        if (pendings.isEmpty()) {
            System.out.println(">> Nenhuma carga pendente encontrada.");
            return;
        }

        System.out.println("\n================ LISTA DE CARGAS PENDENTES ================");
        System.out.printf("| %-4s | %-34s | %-16s | %-7s |\n", "ID", "Rota (Origem -> Destino)", "Data Criação", "Tipo");
        System.out.println("-----------------------------------------------------------------------");

        for (int i = 0; i < pendings.size(); i++) {
            FreightDTO f = pendings.get(i);
            System.out.println((i + 1) + ". " + controller.formatFreightLine(f));
        }
        System.out.println("=======================================================================");

        int idx = Utility.readIntegerFromConsole("Selecione a Carga (Índice): ") - 1;

        if (idx >= 0 && idx < pendings.size()) {
            planRouteFlow(pendings.get(idx));
        } else {
            System.out.println("Invalid Selection.");
        }
    }

    private void createFreight() {
        System.out.println("\n--- Create New Freight ---");

        int inputFreightID = Utility.readIntegerFromConsole("Freight ID:");
        int originId = Utility.readIntegerFromConsole("Origin Station ID: ");
        int destId = Utility.readIntegerFromConsole("Destination Station ID: ");

        Date date = null;
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        dateFormat.setLenient(false);

        while (date == null) {
            String dateStr = Utility.readLineFromConsole("Enter date and time (dd-MM-yyyy HH:mm): ");
            try {
                date = dateFormat.parse(dateStr);
            } catch (ParseException e) {
                System.out.println("Invalid format. Use day-month-year hour:minute (e.g., 25-12-2025 14:30).");
            }
        }

        System.out.println("\n--- Available Freight/Wagon Types ---");

        int type = 0;
        Map<String, Integer> types = getAllFreightTypes();

        while (!types.containsValue(type)) {

            for (Map.Entry<String, Integer> entry : types.entrySet()) {
                System.out.printf("ID: %d | Type: %s%n", entry.getValue(), entry.getKey());
            }
            System.out.println("-------------------------------------");

            type = Utility.readIntegerFromConsole("Select Freight Type (ID from list above): ");
        }


        int createdId = controller.createFreight(inputFreightID, originId, destId, type, date);
        if (createdId > 0) {
            System.out.println("Freight Created with ID: " + createdId);
            // Construct DTO to proceed immediately
            FreightDTO newFreight = new FreightDTO(createdId, originId, destId, new Date(), type);
            planRouteFlow(newFreight);
        } else {
            System.out.println("Failed to create freight.");
        }
    }

    private void planRouteFlow(FreightDTO freight) {
        System.out.println("\nPlanning for Freight: " + freight.getFreightID());
        System.out.println(controller.getOriginAndDestination(freight));

        // 1. Load at origin (user selects quantity only)
        Map<GoodType, Integer> load = getLoadCargoMap(freight.getFreightType());

        if (load.isEmpty()) {
            System.out.println("No Allowed Cargo.");
            return;
        }

        Map<GoodType, Integer> unload = new HashMap<>(load);

        controller.planRoute(freight, load, unload);

        LinkedList<Station> path = controller.getPlannedPath();
        if (path == null) {
            System.out.println("No path found between the stations!");
        } else {
            System.out.println("\n--- Planned Route ---");
            for (Station s : path) {
                System.out.print(s.getName() + " (ID:" + s.getId() + ") -> ");
            }
            System.out.println("END");

            System.out.println("Cargo Loaded:");
            load.forEach((k, v) -> System.out.println(" - " + k.getType() + " (ID: " + k.getId() + "): " + v));

            System.out.println("Cargo Unloaded:");
            unload.forEach((k, v) -> System.out.println(" - " + k.getType() + " (ID: " + k.getId() + "): " + v));

            if (controller.saveCurrentPlan()) {
                System.out.println("\nRoute Saved Successfully");
            }
        }
    }

    /** User selects cargo to load at origin */
    private Map<GoodType, Integer> getLoadCargoMap(int  freightType) {
        Map<GoodType, Integer> map = new HashMap<>();
        Map<String, Integer> cargoMap = controller.getAllowedCargo(freightType); // all available cargo
        List<GoodType> cargoList = new ArrayList<>();
        cargoMap.forEach((name, id) -> cargoList.add(new GoodType(id, name)));

        System.out.println("\n--- Define Cargo to Load at Origin ---");

        if (cargoMap.isEmpty()) {
            return null;
        }

        while (true) {

            if (cargoList.isEmpty()) {
                break;
            }

            int i = 0;
            for (GoodType gt : cargoList) {
                System.out.println((i + 1) + ". " + gt.getType() + " (ID: " + gt.getId() + ")");
                i++;
            }
            System.out.println("0. Done");
            int opt = Utility.readIntegerFromConsole("Select cargo by number: ");
            if (opt == 0)
                break;
            if (opt < 0 || opt > cargoList.size()) {
                System.out.println("Invalid selection!");
                continue;
            }

            // Re-get correct item based on 0-based index
            GoodType selected = cargoList.get(opt - 1);

            int qty = Utility.readIntegerFromConsole("Quantity: ");

            if (qty < 0) {
                System.out.println("Invalid quantity!");
                continue;
            }

            map.put(selected, qty);
        }
        return map;
    }

    public Map<String, Integer> getAllFreightTypes() {
        return controller.getFreightTypes();
    }

}